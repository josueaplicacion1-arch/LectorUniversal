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
        root.addView(art, LinearLayout.LayoutParams(-1, 0, 1f))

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
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private fun color(c: Int) { p.color = c; p.shader = null; p.style = Paint.Style.FILL }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val w = width.toFloat(); val h = height.toFloat()
            val top = when(scene) { 3,4 -> Color.rgb(18,25,58); 5 -> Color.rgb(12,20,43); else -> Color.rgb(24,39,66) }
            val bottom = when(scene) { 3,4 -> Color.rgb(42,35,89); 5 -> Color.rgb(22,49,86); else -> Color.rgb(9,15,31) }
            p.shader = LinearGradient(0f,0f,w,h,top,bottom,Shader.TileMode.CLAMP)
            c.drawRect(0f,0f,w,h,p); p.shader = null
            // Soft ambient lights and architectural shapes form an original illustrated backdrop.
            color(Color.argb(35,110,175,255)); c.drawCircle(w*.18f,h*.18f,w*.22f,p)
            color(Color.argb(28,95,125,255)); c.drawCircle(w*.83f,h*.25f,w*.27f,p)
            color(Color.rgb(31,45,70)); c.drawRect(0f,h*.68f,w,h,p)
            color(Color.rgb(45,61,88))
            for(i in 0..5) c.drawRoundRect(RectF(i*w/5f+8,h*.25f,i*w/5f+w*.12f,h*.68f),8f,8f,p)
            color(Color.rgb(12,20,37)); c.drawRect(w*.05f,h*.63f,w*.95f,h*.70f,p)
            // Two original, stylized character silhouettes.
            drawPerson(c,w*.34f,h*.70f,scene == 3 || scene == 4, false)
            if(scene != 3 && scene != 4) drawPerson(c,w*.68f,h*.70f,false,true)
            if(scene == 3 || scene == 4) {
                color(Color.argb(65,85,170,255)); c.drawCircle(w*.5f,h*.38f,w*.22f,p)
                color(Color.rgb(130,205,255)); c.drawCircle(w*.5f,h*.38f,9f,p)
                color(Color.argb(90,90,175,255)); c.drawCircle(w*.5f,h*.38f,w*.16f,p)
                p.style = Paint.Style.STROKE; p.strokeWidth = 3f
                color(Color.rgb(125,190,255)); p.style = Paint.Style.STROKE
                c.drawCircle(w*.5f,h*.38f,w*.20f,p); p.style = Paint.Style.FILL
                if(scene == 4) {
                    val cols = intArrayOf(Color.RED,Color.CYAN,Color.YELLOW,Color.GREEN)
                    for(i in 0..3) { color(cols[i]); c.drawCircle(w*(.32f+i*.12f),h*.23f,8f,p) }
                }
            }
            val caption = when(scene) { 0 -> "ASOCIACIÓN DE CAZADORES"; 1 -> "SALA DE EVALUACIÓN"; 2 -> "RESULTADO DEL ANÁLISIS"; 3 -> "LECTURA DE MANÁ"; 4 -> "CLASIFICACIÓN: RANGO S"; else -> "UN NUEVO DESTINO COMIENZA" }
            color(Color.WHITE); p.textSize = 13f; p.typeface = Typeface.create("sans-serif-medium",Typeface.BOLD)
            p.textAlign = Paint.Align.CENTER
            c.drawText(caption,w/2f,h*.91f,p)
        }
        private fun drawPerson(c: Canvas, x: Float, base: Float, mage: Boolean, dark: Boolean) {
            color(if(dark) Color.rgb(8,13,24) else Color.rgb(20,28,45))
            c.drawOval(RectF(x-28,base-18,x+28,base+2),p)
            color(if(dark) Color.rgb(17,25,42) else Color.rgb(42,55,78))
            c.drawRoundRect(RectF(x-20,base-105,x+20,base-22),14f,14f,p)
            color(if(dark) Color.rgb(22,28,42) else Color.rgb(198,158,133))
            c.drawCircle(x,base-123,18f,p)
            color(if(dark) Color.rgb(5,9,18) else Color.rgb(25,22,28))
            c.drawArc(RectF(x-19,base-143,x+19,base-108),180f,180f,true,p)
            if(mage) {
                color(Color.rgb(100,175,255)); c.drawCircle(x+30,base-83,6f,p)
            }
        }
    }
}
