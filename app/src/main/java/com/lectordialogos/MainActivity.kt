package com.lectordialogos

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class MainActivity : Activity() {
    private val captureRequest = 4102
    private val notificationRequest = 4103
    private var pendingCapture = false
    private lateinit var voiceSpinner: Spinner
    private lateinit var speedLabel: TextView
    private lateinit var speedBar: SeekBar
    private var voiceNames = listOf<String>()
    private var voiceLabels = listOf<String>()
    private var previewTts: TextToSpeech? = null
    private var previewTtsReady = false
    private var skipFirstVoiceSelection = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(24,24,24,24) }
        root.addView(TextView(this).apply { text="LectorDialogos"; textSize=27f; gravity=Gravity.CENTER })
        root.addView(TextView(this).apply { text="Inicia la captura y abre Summertime Saga. La lectura automática buscará los diálogos en la parte inferior. También puedes elegir una zona manual desde el botón flotante 📖."; textSize=15f; gravity=Gravity.CENTER; setPadding(0,14,0,16) })
        root.addView(actionButton("INICIAR LECTURA") { startReadingFlow() })
        root.addView(actionButton("Detener lectura") { startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_STOP)) })
        root.addView(TextView(this).apply { text="Voz para leer"; textSize=17f; setPadding(0,18,0,4) })
        voiceSpinner=Spinner(this)
        root.addView(voiceSpinner)
        root.addView(TextView(this).apply { text="Velocidad de lectura"; textSize=17f; setPadding(0,14,0,0) })
        speedLabel=TextView(this).apply { text="100%"; gravity=Gravity.CENTER }
        root.addView(speedLabel)
        speedBar=SeekBar(this).apply { max=150; progress=(getSharedPreferences("reader",0).getInt("speechRate",100)-50).coerceIn(0,150) }
        root.addView(speedBar)
        speedBar.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){ val rate=p+50; speedLabel.text="${rate}%"; getSharedPreferences("reader",0).edit().putInt("speechRate",rate).apply() }
            override fun onStartTrackingTouch(s:SeekBar?) {}
            override fun onStopTrackingTouch(s:SeekBar?) {}
        })
        root.addView(actionButton("PROBAR VOZ") { testSelectedVoice() })
        setContentView(root)
        speedLabel.text="${speedBar.progress+50}%"
        loadVoices()
        requestNotificationPermissionIfNeeded()
    }

    private fun actionButton(label:String, action:()->Unit)=Button(this).apply { text=label; setOnClickListener{action()}; layoutParams=LinearLayout.LayoutParams(-1,-2).apply{topMargin=8} }

    private fun loadVoices(){
        previewTts=TextToSpeech(this){ status ->
            if(status!=TextToSpeech.SUCCESS){
                runOnUiThread { Toast.makeText(this,"Android no pudo iniciar el motor de voz. Revisa Texto a voz en los ajustes del teléfono.",Toast.LENGTH_LONG).show() }
                return@TextToSpeech
            }
            val engine = previewTts ?: run {
                runOnUiThread { Toast.makeText(this, "No se pudo preparar el motor de voz.", Toast.LENGTH_LONG).show() }
                return@TextToSpeech
            }
            runCatching {
                engine.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            }
            var languageResult = engine.setLanguage(Locale("es", "ES"))
            if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) languageResult = engine.setLanguage(Locale("es"))
            val all = (engine.voices ?: emptySet()).filter { it.locale.language.equals("es", true) }.sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.name }))
            voiceNames=all.map{it.name}
            voiceLabels=all.mapIndexed { i,v ->
                val n=v.name.lowercase(Locale.ROOT)
                val gender=when { listOf("female","femen","woman","mujer").any{n.contains(it)} -> "femenina"; listOf("male","masc","man","hombre").any{n.contains(it)} -> "masculina"; else -> "español" }
                "Voz ${i+1} ($gender)"
            }
            if(voiceLabels.isEmpty()) voiceLabels=listOf("Voz predeterminada del teléfono")
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) { runOnUiThread { Toast.makeText(this@MainActivity, "Reproduciendo voz…", Toast.LENGTH_SHORT).show() } }
                override fun onDone(utteranceId: String?) {}
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { runOnUiThread { Toast.makeText(this@MainActivity, "El motor de voz no pudo reproducir el audio.", Toast.LENGTH_LONG).show() } }
                override fun onError(utteranceId: String?, errorCode: Int) { runOnUiThread { Toast.makeText(this@MainActivity, "Error del motor de voz ($errorCode). Revisa sus datos de voz.", Toast.LENGTH_LONG).show() } }
            })
            previewTtsReady = true
            runOnUiThread {
                voiceSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,voiceLabels)
                val saved=getSharedPreferences("reader",0).getString("voiceName",null)
                val idx=voiceNames.indexOf(saved); if(idx>=0) voiceSpinner.setSelection(idx)
                voiceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(p: AdapterView<*>?) {}
                    override fun onItemSelected(p: AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) {
                        if (skipFirstVoiceSelection) { skipFirstVoiceSelection = false; return }
                        if (pos < voiceNames.size) {
                            getSharedPreferences("reader", 0).edit().putString("voiceName", voiceNames[pos]).apply()
                            engine.voices?.firstOrNull { it.name == voiceNames[pos] }?.let { engine.setVoice(it) }
                            previewSelectedVoice("Hola. Esta es la voz que has seleccionado.")
                        } else {
                            Toast.makeText(this@MainActivity, "Se usará la voz predeterminada de Android.", Toast.LENGTH_SHORT).show()
                            previewSelectedVoice("Hola. Esta es la voz predeterminada del teléfono.")
                        }
                    }
                }
                if(languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED)
                    Toast.makeText(this,"No se encontraron datos de voz en español. Pulsa PROBAR VOZ para comprobarlo y revisa Texto a voz en Ajustes.",Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun testSelectedVoice() { previewSelectedVoice("Hola. Esta es una prueba de voz de LectorDialogos.") }

    private fun previewSelectedVoice(message: String) {
        val engine = previewTts
        if (engine == null || !previewTtsReady) { Toast.makeText(this, "El motor de voz todavía se está preparando. Espera unos segundos y vuelve a probar.", Toast.LENGTH_LONG).show(); return }
        val rate = getSharedPreferences("reader", 0).getInt("speechRate", 100).coerceIn(50, 200)
        engine.setSpeechRate(rate / 100f)
        val pos = voiceSpinner.selectedItemPosition
        if (pos in voiceNames.indices) {
            engine.voices?.firstOrNull { it.name == voiceNames[pos] }?.let { engine.setVoice(it) }
        } else engine.voices?.firstOrNull { it.locale.language.equals("es", true) }?.let { engine.setVoice(it) }
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f); putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC) }
        val result = engine.speak(message, TextToSpeech.QUEUE_FLUSH, params, "voice-test-${System.currentTimeMillis()}")
        if (result != TextToSpeech.SUCCESS) Toast.makeText(this, "Android rechazó la reproducción. Comprueba el motor Texto a voz y sus datos de español.", Toast.LENGTH_LONG).show()
    }

    private fun requestNotificationPermissionIfNeeded(){
        if(Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), notificationRequest)
    }
    private fun startReadingFlow(){
        if(!Settings.canDrawOverlays(this)){
            pendingCapture=true
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this,"Activa 'Mostrar sobre otras aplicaciones' y vuelve aquí.",Toast.LENGTH_LONG).show()
            return
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("Compartir pantalla")
            .setMessage("Cuando Android pregunte qué deseas compartir, elige Toda la pantalla o Pantalla completa, no Una sola aplicación. Así LectorDialogos podrá detectar los diálogos de otras aplicaciones.")
            .setPositiveButton("Continuar") { _, _ -> requestCapturePermission() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    override fun onResume(){ super.onResume(); if(pendingCapture && Settings.canDrawOverlays(this)){ pendingCapture=false; requestCapturePermission() } }
    private fun requestCapturePermission(){
        val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(),captureRequest)
    }
    @Deprecated("Permiso de captura de pantalla")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==captureRequest){
            if(resultCode==RESULT_OK && data!=null){
                val i=Intent(this,CaptureService::class.java).putExtra(CaptureService.EXTRA_RESULT_CODE,resultCode).putExtra(CaptureService.EXTRA_RESULT_DATA,data)
                if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                startService(Intent(this,OverlayService::class.java))
                Toast.makeText(this,"Captura activa. Abre Summertime Saga: la lectura automática de diálogos está preparada. Toca 📖 para cambiar el modo.",Toast.LENGTH_LONG).show()
            } else Toast.makeText(this,"No se concedió el permiso de captura. No se puede leer la pantalla.",Toast.LENGTH_LONG).show()
        }
    }
    override fun onDestroy() {
        previewTtsReady = false
        previewTts?.stop(); previewTts?.shutdown(); previewTts = null
        super.onDestroy()
    }
}
