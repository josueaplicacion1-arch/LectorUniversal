package com.solo.josue

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.FrameLayout
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var art: SceneArt
    private lateinit var speaker: TextView
    private lateinit var dialogue: TextView
    private lateinit var next: Button
    private lateinit var choices: LinearLayout
    private var step = 0
    private var branch = ""

    private data class Line(val name: String, val text: String, val scene: Int)
    private val story = listOf(
        Line("NARRADOR", "Asociación de Cazadores. Una mañana tranquila, decenas de personas esperan para conocer su rango.", 0),
        Line("JOSUÉ", "Hola. ¿También estás esperando tu análisis de rango?", 0),
        Line("SUNG JIN-WOO", "Sí... Es mi primera vez. ¿Y tú?", 0),
        Line("JOSUÉ", "La mía también. Por cierto, soy Josué. ¿Cómo te llamas?", 0),
        Line("SUNG JIN-WOO", "Sung Jin-Woo. Mucho gusto.", 0),
        Line("NARRADOR", "Un empleado abre la puerta y llama al siguiente participante. Jin-Woo se pone de pie.", 1),
        Line("JOSUÉ", "¡Suerte, Jin-Woo! Espero que te vaya bien.", 1),
        Line("NARRADOR", "Minutos después, Jin-Woo sale de la sala. Su resultado no parece haber sorprendido a nadie.", 2),
        Line("SUNG JIN-WOO", "Bueno... supongo que todo sigue igual para mí.", 2),
        Line("NARRADOR", "Ahora es el turno de Josué. Entra en la sala de evaluación y coloca la mano sobre el cristal mágico.", 3),
        Line("EXAMINADOR", "Un momento... ¿Qué está pasando con el medidor?", 3),
        Line("NARRADOR", "El cristal se ilumina con una intensidad extraordinaria. Los examinadores intercambian miradas incrédulas.", 4),
        Line("EXAMINADOR", "¡Rango S! ¡Es un cazador de rango S!", 4),
        Line("NARRADOR", "El informe revela una afinidad mágica excepcional: fuego, agua, aire y tierra. Otras capacidades permanecen sin clasificar.", 4),
        Line("JOSUÉ", "¿Rango S...? No esperaba algo así. Tendré que aprender a controlar todo esto.", 4),
        Line("NARRADOR", "Al salir, Josué vuelve a encontrarse con Jin-Woo. Sin saberlo, sus destinos acaban de cruzarse.", 5),
        Line("SUNG JIN-WOO", "¡Josué! ¿Cómo te fue?", 5),
        Line("JOSUÉ", "Parece que soy rango S. Todavía no entiendo muy bien qué significa, pero espero que volvamos a coincidir.", 5),
        Line("SUNG JIN-WOO", "¡Vaya! Felicidades. Seguro que nos veremos por ahí.", 5),
        Line("NARRADOR", "FIN DE LA DEMOSTRACIÓN · El comienzo de una historia que cambiará el mundo de los cazadores.", 5)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 12, 27)
        window.navigationBarColor = Color.rgb(7, 12, 27)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 12, 27))
            setPadding(18, 12, 18, 18)
        }
        val title = TextView(this).apply {
            text = "SOLO LEVELING  ·  JOSUÉ"
            setTextColor(Color.rgb(130, 190, 255)); textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER; letterSpacing = 0.16f
            setPadding(0, 4, 0, 10)
        }
        art = SceneArt(this)
        root.addView(title, LinearLayout.LayoutParams(-1, 38))
        root.addView(art, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 13, 16, 12)
            background = rounded(Color.rgb(14, 24, 46), 22)
        }
        speaker = TextView(this).apply {
            textSize = 13f; setTextColor(Color.rgb(104, 177, 255))
            typeface = Typeface.DEFAULT_BOLD
        }
        dialogue = TextView(this).apply {
            textSize = 17f; setTextColor(Color.WHITE)
            setLineSpacing(5f, 1f); setPadding(0, 8, 0, 12)
        }
        choices = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        next = Button(this).apply {
            text = "CONTINUAR  ›"
            isAllCaps = false; textSize = 15f
            setTextColor(Color.WHITE); background = rounded(Color.rgb(31, 105, 205), 14)
            setOnClickListener { advance() }
        }
        panel.addView(speaker)
        panel.addView(dialogue)
        panel.addView(choices)
        panel.addView(next, LinearLayout.LayoutParams(-1, 52))
        root.addView(panel, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))
        setContentView(root)
        showLine()
    }

    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
    }

    private fun advance() {
        if (step == 1 && branch.isEmpty()) {
            choices.removeAllViews()
            addChoice("Saludarlo con confianza") { branch = "friendly"; step++; showLine() }
            addChoice("Preguntarle si está nervioso") { branch = "nervous"; step++; showLine() }
            next.visibility = View.GONE
            return
        }
        if (step == 2 && branch.isNotEmpty()) {
            // The selected response is reflected in the following dialogue.
        }
        if (step < story.lastIndex) step++ else step = 0
        showLine()
    }

    private fun addChoice(label: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = label; isAllCaps = false; textSize = 14f
            setTextColor(Color.WHITE); background = rounded(Color.rgb(35, 65, 105), 12)
            setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(-1, 48); lp.bottomMargin = 7
        choices.addView(b, lp)
    }

    private fun showLine() {
        val line = story[step]
        speaker.text = line.name
        dialogue.text = line.text
        art.scene = line.scene
        art.invalidate()
        choices.removeAllViews()
        next.visibility = View.VISIBLE
        if (step == story.lastIndex) next.text = "VOLVER A COMENZAR  ↻" else next.text = "CONTINUAR  ›"
        if (step == 2 && branch.isNotEmpty()) {
            dialogue.text = if (branch == "friendly")
                "JOSUÉ: ¡Mucho gusto! Espero que nos vaya bien a los dos.\n\nSUNG JIN-WOO: Gracias. Lo mismo digo."
            else
                "JOSUÉ: ¿Estás nervioso por el resultado?\n\nSUNG JIN-WOO: Un poco, pero ya veremos qué sucede."
        }
    }

    private class SceneArt(context: android.content.Context) : View(context) {
        var scene = 0
        private val waiting = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.scene_waiting)
        private val josue = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.scene_josue)
        private val jinwoo = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.scene_jinwoo)
        private val rankS = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.scene_rank_s)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val measuredWidth = MeasureSpec.getSize(widthMeasureSpec)
            val measuredHeight = (measuredWidth * 9f / 16f).toInt()
            setMeasuredDimension(measuredWidth, measuredHeight)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val bitmap = when (scene) { 3, 4 -> rankS; 1 -> josue; 2 -> jinwoo; else -> waiting }
            val vw = width.toFloat(); val vh = height.toFloat()
            val scale = maxOf(vw / bitmap.width, vh / bitmap.height)
            val sw = bitmap.width * scale; val sh = bitmap.height * scale
            val left = (vw - sw) / 2f; val top = (vh - sh) / 2f
            canvas.drawBitmap(bitmap, null, RectF(left, top, left + sw, top + sh), paint)
            if (scene == 3 || scene == 4) {
                val cx = vw * .5f; val cy = vh * .48f
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(if (scene == 4) 105 else 65, 92, 174, 255)
                    style = Paint.Style.FILL
                    maskFilter = android.graphics.BlurMaskFilter(42f, android.graphics.BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawCircle(cx, cy, minOf(vw, vh) * .19f, glow)
                glow.maskFilter = null; glow.color = Color.argb(190, 160, 215, 255)
                glow.style = Paint.Style.STROKE; glow.strokeWidth = 3f
                canvas.drawCircle(cx, cy, minOf(vw, vh) * .19f, glow)
                if (scene == 4) {
                    val colors = intArrayOf(Color.rgb(255,95,70), Color.CYAN, Color.YELLOW, Color.GREEN)
                    for (i in colors.indices) {
                        glow.color = colors[i]; glow.style = Paint.Style.FILL
                        canvas.drawCircle(vw * (.35f + i * .10f), vh * .28f, 8f, glow)
                    }
                }
            }
            val caption = when (scene) {
                0 -> "ASOCIACIÓN DE CAZADORES"; 1 -> "SALA DE EVALUACIÓN"
                2 -> "RESULTADO DEL ANÁLISIS"; 3 -> "LECTURA DE MANÁ"
                4 -> "CLASIFICACIÓN: RANGO S"; else -> "UN NUEVO DESTINO COMIENZA"
            }
            val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                textAlign = Paint.Align.CENTER; setShadowLayer(5f, 0f, 2f, Color.BLACK)
            }
            canvas.drawText(caption, vw / 2f, vh * .94f, label)
        }
    }
}