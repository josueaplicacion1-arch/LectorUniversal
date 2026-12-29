package com.lectordialogos

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var controls: LinearLayout? = null
    private var selector: RegionSelectorView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Settings.canDrawOverlays(this)) showBubble()
    }
    private fun params(width: Int, height: Int, flags: Int = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) =
        WindowManager.LayoutParams(width, height, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START }

    private fun showBubble() {
        if (bubble != null) return
        val view = TextView(this).apply {
            text = "📖"; textSize = 23f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xff285ab4.toInt()); setStroke(2, Color.WHITE) }
            setOnTouchListener(object : View.OnTouchListener {
                var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
                override fun onTouch(v: View, event: MotionEvent): Boolean {
                    val lp = v.layoutParams as WindowManager.LayoutParams
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; startX = lp.x; startY = lp.y; moved = false; return true }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = (event.rawX - downX).toInt(); val dy = (event.rawY - downY).toInt()
                            if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 8) moved = true
                            lp.x = startX + dx; lp.y = startY + dy; windowManager.updateViewLayout(v, lp); return true
                        }
                        MotionEvent.ACTION_UP -> { if (!moved) showControls(); return true }
                    }
                    return true
                }
            })
        }
        bubble = view
        windowManager.addView(view, params(58, 58).apply { x = 16; y = 180 })
    }
    private fun showControls() {
        if (controls != null) { removeControls(); return }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(10, 8, 10, 8)
            background = GradientDrawable().apply { setColor(0xfff5f7fc.toInt()); cornerRadius = 18f; setStroke(2, 0xff285ab4.toInt()) }
        }
        fun addButton(label: String, action: () -> Unit) {
            panel.addView(Button(this).apply { text = label; setOnClickListener { action() } }, LinearLayout.LayoutParams(245, -2))
        }
        addButton("🎮 Modo automático Summertime Saga") { startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_AUTO_MODE)); removeControls() }
        addButton("Seleccionar zona manualmente") { removeControls(); selectRegion() }
        addButton("🔊 Probar / activar voz") { startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_TEST_VOICE)); removeControls() }
        addButton("Pausar / reanudar") { startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_TOGGLE_PAUSE)); removeControls() }
        addButton("Detener lectura") { startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_STOP)); removeControls() }
        addButton("Cerrar controles") { removeControls() }
        controls = panel
        val bubbleParams = bubble?.layoutParams as? WindowManager.LayoutParams
        windowManager.addView(panel, params(265, -2).apply { x = bubbleParams?.x ?: 20; y = (bubbleParams?.y ?: 180) + 65 })
    }
    private fun removeControls() { controls?.let { runCatching { windowManager.removeView(it) } }; controls = null }
    private fun selectRegion() {
        if (selector != null) return
        val view = RegionSelectorView(this) {
            selector?.let { runCatching { windowManager.removeView(it) } }; selector = null
        }
        selector = view
        windowManager.addView(view, params(-1, -1, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN))
    }
    override fun onDestroy() {
        removeControls()
        bubble?.let { runCatching { windowManager.removeView(it) } }
        selector?.let { runCatching { windowManager.removeView(it) } }
        bubble = null; selector = null; super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
