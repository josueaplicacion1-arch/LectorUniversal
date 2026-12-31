package com.josue.sololevelingprueba

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    private var scene = 0
    private lateinit var art: SceneArt
    private lateinit var counter: TextView
    private lateinit var caption: TextView
    private val lines = listOf(
        "Seúl — Asociación de Cazadores. Sung Jin-Woo llega para realizar su evaluación de rango.",
        "En el interior, Jin-Woo espera su turno mientras observa a los cazadores y al personal.",
        "Ha llegado el momento de la medición. El cristal mágico se prepara para analizar su energía.",
        "La evaluación termina. El personal registra el resultado y prepara el informe oficial."
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility = 5894 or 1024 or 512
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.BLACK) }
        art = SceneArt()
        root.addView(art, LinearLayout.LayoutParams(-1, 0, 1f))
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22,8,22,9); setBackgroundColor(Color.rgb(5,10,23)) }
        counter = TextView(this).apply { textSize=11f; setTextColor(Color.CYAN); typeface=Typeface.DEFAULT_BOLD }
        caption = TextView(this).apply { textSize=16f; setTextColor(Color.WHITE); setPadding(0,4,0,0) }
        val hint = TextView(this).apply { text="TOCA LA PANTALLA PARA CONTINUAR  ›"; textSize=10f; gravity=Gravity.RIGHT; setTextColor(0xff9db4cc.toInt()) }
        panel.addView(counter); panel.addView(caption); panel.addView(hint)
        root.addView(panel, LinearLayout.LayoutParams(-1,-2))
        setContentView(root); updateScene()
        root.setOnClickListener { scene=(scene+1)%4; updateScene() }
    }
    private fun updateScene(){ counter.text="ESCENA ${scene+1} / 4"; caption.text=lines[scene]; art.invalidate() }

    inner class SceneArt : View(this@MainActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val scenes: Bitmap = assets.open("scenes.jpg").use { BitmapFactory.decodeStream(it) }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val col = scene % 2
            val row = scene / 2
            val src = Rect(col * 256, row * 144, (col + 1) * 256, (row + 1) * 144)
            val dst = Rect(0, 0, width, height)
            canvas.drawBitmap(scenes, src, dst, paint)
        }
    }
}
