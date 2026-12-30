package com.solo.josue

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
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
            setPadding(dp(14), dp(30), dp(14), dp(24))
        }
        val title = TextView(this).apply {
            text = "SOLO LEVELING  ·  JOSUÉ"
            setTextColor(Color.rgb(130, 190, 255))
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(38)))

        val frame = FrameLayout(this).apply {
            background = rounded(Color.rgb(15, 28, 48), 16)
            clipToOutline = true
        }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Ilustración de la historia"
            setBackgroundColor(Color.rgb(20, 38, 62))
            setImageResource(R.drawable.scene_waiting)
        }
        frame.addView(image, FrameLayout.LayoutParams(-1, -1))
        // Tocar la ilustración también avanza la historia, como en una novela visual.
        frame.setOnClickListener { advanceStory() }
        caption = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(7), dp(8), dp(7))
            background = rounded(Color.argb(190, 5, 12, 26), 10)
        }
        val cp = FrameLayout.LayoutParams(-1, dp(34), Gravity.BOTTOM)
        cp.setMargins(dp(10), 0, dp(10), dp(10))
        frame.addView(caption, cp)
        val sceneWidthPx = resources.displayMetrics.widthPixels - dp(28)
        val sceneHeightPx = sceneWidthPx * 9 / 16
        root.addView(frame, LinearLayout.LayoutParams(-1, sceneHeightPx).apply {
            topMargin = dp(5); bottomMargin = dp(12)
        })

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            background = rounded(Color.rgb(14, 24, 46), 18)
        }
        speaker = TextView(this).apply {
            setTextColor(Color.rgb(104, 177, 255))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
        }
        dialogue = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 17f
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, dp(9), 0, dp(12))
        }
        next = Button(this).apply {
            text = "CONTINUAR  ›"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(31, 105, 205), 13)
            minHeight = dp(48)
            setOnClickListener { advanceStory() }
        }
        panel.addView(speaker)
        panel.addView(dialogue)
        panel.addView(next, LinearLayout.LayoutParams(-1, dp(50)))
        root.addView(panel, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))
        // La zona de diálogo también responde al toque; el botón sigue disponible.
        panel.setOnClickListener { advanceStory() }
        setContentView(root)
        showLine()
    }

    private fun advanceStory() {
        index = if (index < story.lastIndex) index + 1 else 0
        showLine()
    }

    private fun showLine() {
        val line = story[index]
        speaker.text = line.who
        dialogue.text = line.words
        caption.text = line.place
        next.text = if (index == story.lastIndex) "VOLVER A COMENZAR  ↻" else "CONTINUAR  ›"
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density + 0.5f).toInt()
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
}