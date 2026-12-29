package com.lectordialogos

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class CaptureService : Service(), TextToSpeech.OnInitListener {
    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val ACTION_TOGGLE_PAUSE = "com.lectordialogos.PAUSE"
        const val ACTION_STOP = "com.lectordialogos.STOP"
        const val ACTION_TEST_VOICE = "com.lectordialogos.TEST_VOICE"
        const val ACTION_REGION_UPDATED = "com.lectordialogos.REGION_UPDATED"
        private const val CHANNEL_ID = "lector_capture"
    }
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var worker: HandlerThread? = null
    private var workerHandler: Handler? = null
    private var tts: TextToSpeech? = null
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val processing = AtomicBoolean(false)
    @Volatile private var paused = false
    private var lastText = ""
    private var candidateText = ""
    private var candidateCount = 0
    private var lastFrameAt = 0L
    @Volatile private var ttsReady = false
    @Volatile private var ttsLanguageAvailable = false
    @Volatile private var pendingText: String? = null

    override fun onCreate() { super.onCreate(); tts = TextToSpeech(this, this); createChannel() }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PAUSE -> {
                paused = !paused
                if (paused) { tts?.stop(); pendingText = null }
                Log.i("LectorDialogos", if (paused) "Lectura pausada" else "Lectura reanudada")
                return START_STICKY
            }
            ACTION_STOP -> { stopCapture(); stopSelf(); return START_NOT_STICKY }
            ACTION_TEST_VOICE -> { paused = false; speakText("La voz de LectorDialogos está activa. Estoy listo para leer los diálogos."); return START_STICKY }
            ACTION_REGION_UPDATED -> { lastText = ""; candidateText = ""; candidateCount = 0; paused = false; Log.i("LectorDialogos", "Nueva zona seleccionada; reiniciando detección OCR"); android.widget.Toast.makeText(this, "Zona activada. Buscando texto para leer…", android.widget.Toast.LENGTH_SHORT).show(); return START_STICKY }
        }
        @Suppress("DEPRECATION")
        val data = intent?.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        if (data != null && projection == null) {
            try {
                val notification = buildNotification()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION) else startForeground(1, notification)
                beginCapture(resultCode, data)
                Log.i("LectorDialogos", "Captura iniciada correctamente")
            } catch (error: Exception) {
                Log.e("LectorDialogos", "No se pudo iniciar la captura de pantalla", error)
                stopCapture(); stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun beginCapture(resultCode: Int, data: Intent) {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        val readerPrefs = getSharedPreferences("reader", Context.MODE_PRIVATE)
        readerPrefs.edit().putBoolean("autoSummertime", false).apply()
        worker = HandlerThread("lector-ocr").also { it.start() }
        workerHandler = Handler(worker!!.looper)
        imageReader = ImageReader.newInstance(metrics.widthPixels, metrics.heightPixels, android.graphics.PixelFormat.RGBA_8888, 3)
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = manager.getMediaProjection(resultCode, data)
        projection?.registerCallback(object : MediaProjection.Callback() { override fun onStop() { stopSelf() } }, workerHandler)
        imageReader?.setOnImageAvailableListener({ reader -> processFrame(reader) }, workerHandler)
        virtualDisplay = projection?.createVirtualDisplay("LectorDialogos", metrics.widthPixels, metrics.heightPixels, metrics.densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader?.surface, null, workerHandler)
            ?: throw IllegalStateException("Android no creó la pantalla virtual")
        Log.i("LectorDialogos", "Captura y OCR preparados. Pantalla: ${metrics.widthPixels}x${metrics.heightPixels}")
    }

    private fun processFrame(reader: ImageReader) {
        val image = try { reader.acquireLatestImage() ?: return } catch (error: Exception) { Log.e("LectorDialogos", "Error al obtener imagen de pantalla", error); return }
        if (paused || System.currentTimeMillis() - lastFrameAt < 800 || !processing.compareAndSet(false, true)) { image.close(); return }
        lastFrameAt = System.currentTimeMillis()
        var crop: Bitmap? = null
        try {
            val plane = image.planes[0]
            val paddedWidth = plane.rowStride / plane.pixelStride
            val padded = Bitmap.createBitmap(paddedWidth, image.height, Bitmap.Config.ARGB_8888)
            padded.copyPixelsFromBuffer(plane.buffer); image.close()
            val full = Bitmap.createBitmap(padded, 0, 0, image.width, image.height); padded.recycle()
            val prefs = getSharedPreferences("reader", Context.MODE_PRIVATE)
            val normalized = prefs.getBoolean("normalizedRegion", false)
            val rawLeft = prefs.getInt("left", 0)
            val rawTop = prefs.getInt("top", 0)
            val rawRight = prefs.getInt("right", if (normalized) 10000 else full.width)
            val rawBottom = prefs.getInt("bottom", if (normalized) 10000 else full.height)
            val leftValue = if (normalized) rawLeft * full.width / 10000 else rawLeft
            val topValue = if (normalized) rawTop * full.height / 10000 else rawTop
            val rightValue = if (normalized) rawRight * full.width / 10000 else rawRight
            val bottomValue = if (normalized) rawBottom * full.height / 10000 else rawBottom
            val left = leftValue.coerceIn(0, full.width - 1); val top = topValue.coerceIn(0, full.height - 1)
            val right = rightValue.coerceIn(left + 1, full.width); val bottom = bottomValue.coerceIn(top + 1, full.height)
            Log.i("LectorDialogos", "Captura recibida: ${full.width}x${full.height}; región manual normalizada=$normalized ($rawLeft,$rawTop)-($rawRight,$rawBottom); recorte=($left,$top)-($right,$bottom)")
            crop = Bitmap.createBitmap(full, left, top, right - left, bottom - top); full.recycle()
            val captured = crop ?: run { processing.set(false); return }
            // Ampliar y mejorar contraste antes de OCR para distinguir mejor las letras del diálogo.
            val enhanced = createOcrBitmap(captured)
            recognizer.process(InputImage.fromBitmap(enhanced, 0))
                .addOnSuccessListener { result ->
                    val text = result.textBlocks.flatMap { it.lines }
                        .map { it.text.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString(". ").replace(Regex("\\s+"), " ").trim()
                    if (text.isBlank()) {
                        candidateText = ""; candidateCount = 0
                        Log.d("LectorDialogos", "OCR activo pero no encontró texto en el recorte ${captured.width}x${captured.height}")
                    }
                    else {
                        Log.d("LectorDialogos", "OCR detectó: $text")
                        if (text == candidateText) candidateCount++ else { candidateText = text; candidateCount = 1 }
                        if (candidateCount >= 2 && text != lastText) {
                            val newDialogue = getNewDialogueText(lastText, text); lastText = text
                            if (!paused && newDialogue.isNotBlank()) { Log.i("LectorDialogos", "Texto estable detectado; enviando a voz"); speakText(newDialogue) }
                        }
                    }
                }
                .addOnFailureListener { error -> Log.e("LectorDialogos", "Falló el reconocimiento OCR en el recorte ${captured.width}x${captured.height}", error) }
                .addOnCompleteListener { enhanced.recycle(); captured.recycle(); processing.set(false) }
        } catch (error: Exception) {
            runCatching { image.close() }; crop?.recycle(); processing.set(false)
            Log.e("LectorDialogos", "Error procesando la imagen capturada", error)
        }
    }


    private fun createOcrBitmap(source: Bitmap): Bitmap {
        val scale = 2
        val output = Bitmap.createBitmap(
            (source.width * scale).coerceAtMost(4096),
            (source.height * scale).coerceAtMost(4096),
            Bitmap.Config.ARGB_8888
        )
        val contrast = 1.55f
        val offset = 128f * (1f - contrast) + 8f
        val matrix = android.graphics.ColorMatrix(floatArrayOf(
            0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, offset,
            0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, offset,
            0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, offset,
            0f, 0f, 0f, 1f, 0f
        ))
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = android.graphics.ColorMatrixColorFilter(matrix)
        }
        android.graphics.Canvas(output).drawBitmap(source, null, android.graphics.Rect(0, 0, output.width, output.height), paint)
        return output
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) { Log.e("LectorDialogos", "No se pudo inicializar TextToSpeech: $status"); ttsReady = false; return }
        val engine = tts ?: return
        runCatching { engine.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()) }
            .onFailure { Log.w("LectorDialogos", "No se pudieron configurar los atributos de audio", it) }
        var languageResult = engine.setLanguage(Locale("es", "ES"))
        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) languageResult = engine.setLanguage(Locale("es"))
        ttsLanguageAvailable = languageResult != TextToSpeech.LANG_MISSING_DATA && languageResult != TextToSpeech.LANG_NOT_SUPPORTED
        if (!ttsLanguageAvailable) {
            val spanishVoice = engine.voices?.firstOrNull { it.locale.language.equals("es", true) }
            if (spanishVoice != null) ttsLanguageAvailable = engine.setVoice(spanishVoice) == TextToSpeech.SUCCESS
        }
        val prefs = getSharedPreferences("reader", Context.MODE_PRIVATE)
        val savedVoiceName = prefs.getString("voiceName", null)
        if (!savedVoiceName.isNullOrBlank()) {
            val selectedVoice = engine.voices?.firstOrNull { it.name == savedVoiceName }
            if (selectedVoice != null) Log.i("LectorDialogos", "Voz seleccionada '$savedVoiceName', resultado=${engine.setVoice(selectedVoice)}")
            else Log.w("LectorDialogos", "La voz guardada no está disponible en el servicio: $savedVoiceName")
        }
        val ratePercent = prefs.getInt("speechRate", 100).coerceIn(50, 200)
        Log.i("LectorDialogos", "Velocidad aplicada: ${ratePercent}%, resultado=${engine.setSpeechRate(ratePercent / 100f)}")
        ttsReady = true
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { Log.d("LectorDialogos", "Comenzó la lectura: $utteranceId") }
            override fun onDone(utteranceId: String?) { Log.d("LectorDialogos", "Terminó la lectura: $utteranceId") }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { Log.e("LectorDialogos", "Error al leer: $utteranceId") }
            override fun onError(utteranceId: String?, errorCode: Int) { Log.e("LectorDialogos", "Error TTS $errorCode: $utteranceId") }
        })
        if (!ttsLanguageAvailable) { Log.e("LectorDialogos", "No hay datos de voz en español instalados en el dispositivo"); pendingText = null; return }
        val waiting = pendingText; pendingText = null
        if (!waiting.isNullOrBlank() && !paused) speakText(waiting)
    }

    private fun getNewDialogueText(previous: String, current: String): String {
        if (previous.isBlank()) return current
        if (current.startsWith(previous, ignoreCase = true)) return current.substring(previous.length).trim().trimStart('.', ':', '-', '—')
        if (previous.contains(current, ignoreCase = true)) return ""
        return current
    }

    private fun speakText(text: String) {
        if (text.isBlank() || paused) return
        if (!ttsReady) { pendingText = text; return }
        if (!ttsLanguageAvailable) { Log.e("LectorDialogos", "No se puede leer: falta una voz española instalada"); return }
        val now = System.currentTimeMillis()
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f); putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC) }
        val result = tts?.speak(text, TextToSpeech.QUEUE_ADD, params, "dialog-$now") ?: TextToSpeech.ERROR
        if (result != TextToSpeech.SUCCESS) { Log.e("LectorDialogos", "TextToSpeech rechazó el texto: $result"); pendingText = text }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Lectura de pantalla", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setContentTitle("LectorDialogos activo").setContentText("Reconociendo y leyendo los diálogos seleccionados")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now).setOngoing(true).build()
    }
    private fun stopCapture() {
        imageReader?.setOnImageAvailableListener(null, null); virtualDisplay?.release(); virtualDisplay = null
        imageReader?.close(); imageReader = null; projection?.stop(); projection = null
        tts?.stop(); pendingText = null; stopForeground(STOP_FOREGROUND_REMOVE)
    }
    override fun onDestroy() {
        stopCapture(); recognizer.close(); tts?.shutdown(); tts = null
        worker?.quitSafely(); worker = null; super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
