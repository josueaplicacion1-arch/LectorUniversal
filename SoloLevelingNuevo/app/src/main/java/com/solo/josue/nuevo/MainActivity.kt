package com.solo.josue.nuevo

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var speaker: TextView
    private lateinit var dialogue: TextView
    private lateinit var caption: TextView
    private lateinit var next: Button
    private var index = 0

    private data class Line(val who: String, val words: String, val place: String)
    private val story = listOf(
        Line("NARRADOR", "Asociación de Cazadores. Una mañana tranquila, decenas de personas esperan para conocer su rango.", "ASOCIACIÓN DE CAZADORES"),
        Line("JOSUÉ", "Hola. ¿También estás esperando tu análisis de rango?", "UNA NUEVA CONVERSACIÓN"),
        Line("SUNG JIN-WOO", "Sí... Es mi primera vez. ¿Y tú?", "SUNG JIN-WOO"),
        Line("JOSUÉ", "La mía también. Por cierto, soy Josué. ¿Cómo te llamas?", "DOS FUTUROS CAZADORES"),
        Line("SUNG JIN-WOO", "Sung Jin-Woo. Mucho gusto.", "DOS FUTUROS CAZADORES"),
        Line("NARRADOR", "Un empleado abre la puerta y llama al siguiente participante. Jin-Woo se pone de pie.", "SALA DE EVALUACIÓN"),
        Line("JOSUÉ", "¡Suerte, Jin-Woo! Espero que te vaya bien.", "SALA DE EVALUACIÓN"),
        Line("NARRADOR", "Minutos después, Jin-Woo sale de la sala. Su resultado no parece haber sorprendido a nadie.", "RESULTADO DEL ANÁLISIS"),
        Line("SUNG JIN-WOO", "Bueno... supongo que todo sigue igual para mí.", "RESULTADO DEL ANÁLISIS"),
        Line("NARRADOR", "Ahora es el turno de Josué. Entra en la sala y coloca la mano sobre el cristal mágico.", "LECTURA DE MANÁ"),
        Line("EXAMINADOR", "Un momento... ¿Qué está pasando con el medidor?", "LECTURA DE MANÁ"),
        Line("NARRADOR", "El cristal se ilumina con una intensidad extraordinaria. Los examinadores intercambian miradas incrédulas.", "PODER MÁGICO DESCONOCIDO"),
        Line("EXAMINADOR", "¡Rango S! ¡Es un cazador de rango S!", "CLASIFICACIÓN: RANGO S"),
        Line("NARRADOR", "El informe revela una afinidad excepcional con fuego, agua, aire y tierra. Otras capacidades permanecen sin clasificar.", "CUATRO AFINIDADES ELEMENTALES"),
        Line("JOSUÉ", "¿Rango S...? No esperaba algo así. Tendré que aprender a controlar todo esto.", "EL DESPERTAR DE JOSUÉ"),
        Line("NARRADOR", "Al salir, Josué vuelve a encontrarse con Jin-Woo. Sin saberlo, sus destinos acaban de cruzarse.", "UN NUEVO ENCUENTRO"),
        Line("SUNG JIN-WOO", "¡Josué! ¿Cómo te fue?", "UN NUEVO ENCUENTRO"),
        Line("JOSUÉ", "Parece que soy rango S. Todavía no entiendo muy bien qué significa, pero espero que volvamos a coincidir.", "UN NUEVO ENCUENTRO"),
        Line("SUNG JIN-WOO", "¡Vaya! Felicidades. Seguro que nos veremos por ahí.", "UNA NUEVA HISTORIA COMIENZA"),
        Line("NARRADOR", "FIN DE LA DEMOSTRACIÓN. Este es solo el comienzo de una historia que cambiará el mundo de los cazadores.", "FIN DEL PRIMER CAPÍTULO")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 12, 27)
        window.navigationBarColor = Color.rgb(7, 12, 27)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 12, 27))
            setPadding(dp(14), dp(26), dp(14), dp(18))
        }
        val title = TextView(this).apply {
            text = "SOLO LEVELING  ·  JOSUÉ"
            setTextColor(Color.rgb(130, 190, 255))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(40)))
        val frame = FrameLayout(this).apply {
            background = rounded(Color.rgb(15, 28, 48), 16)
            clipToOutline = true
        }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Ilustración de la historia"
            setImageResource(R.drawable.scene_waiting)
        }
        frame.addView(image, FrameLayout.LayoutParams(-1, -1))
        frame.setOnClickListener { advanceStory() }
        caption = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(7), dp(8), dp(7))
            background = rounded(Color.argb(190, 5, 12, 26), 10)
        }
        val captionParams = FrameLayout.LayoutParams(-1, dp(38), Gravity.BOTTOM)
        captionParams.setMargins(dp(10), 0, dp(10), dp(10))
        frame.addView(caption, captionParams)
        root.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f).apply { setMargins(0, dp(12), 0, dp(12)) })
        speaker = TextView(this).apply {
            setTextColor(Color.rgb(130, 190, 255))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(speaker, LinearLayout.LayoutParams(-1, dp(28)))
        dialogue = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 17f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(Color.rgb(18, 31, 52), 14)
            setOnClickListener { advanceStory() }
        }
        root.addView(dialogue, LinearLayout.LayoutParams(-1, dp(124)))
        next = Button(this).apply {
            text = "CONTINUAR  ›"
            isAllCaps = false
            textSize = 15f
            setOnClickListener { advanceStory() }
        }
        root.addView(next, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(10) })
        setContentView(root)
        showLine()
    }

    private fun showLine() {
        val line = story[index]
        speaker.text = line.who
        dialogue.text = line.words
        caption.text = line.place
        next.text = if (index == story.lastIndex) "VOLVER A EMPEZAR" else "CONTINUAR  ›"
    }

    private fun advanceStory() {
        index = if (index == story.lastIndex) 0 else index + 1
        showLine()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
