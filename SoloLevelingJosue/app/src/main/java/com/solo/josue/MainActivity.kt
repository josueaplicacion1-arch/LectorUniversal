package com.solo.josue

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var sceneImage: ImageView
    private lateinit var speaker: TextView
    private lateinit var dialogue: TextView
    private lateinit var nextButton: Button
    private lateinit var counter: TextView
    private var current = 0

    private data class Scene(val speaker: String, val text: String, val caption: String)

    private val scenes = listOf(
        Scene("NARRADOR", "Asociación de Cazadores. Una mañana tranquila, varias personas esperan para conocer su rango.", "ASOCIACIÓN DE CAZADORES"),
        Scene("JOSUÉ", "Hola. ¿También estás esperando tu análisis de rango?", "UNA NUEVA CONVERSACIÓN"),
        Scene("SUNG JIN-WOO", "Sí. Es mi primera vez. ¿Y tú?", "SALA DE ESPERA"),
        Scene("JOSUÉ", "La mía también. Por cierto, soy Josué. ¿Cómo te llamas?", "SALA DE ESPERA"),
        Scene("SUNG JIN-WOO", "Sung Jin-Woo. Mucho gusto.", "SALA DE ESPERA"),
        Scene("NARRADOR", "Un empleado abre la puerta y llama al siguiente participante. Jin-Woo se pone de pie.", "LLAMADO A EVALUACIÓN"),
        Scene("JOSUÉ", "¡Suerte, Jin-Woo! Espero que te vaya bien.", "SALA DE EVALUACIÓN"),
        Scene("NARRADOR", "Minutos después, Jin-Woo sale de la sala. Su resultado no parece haber cambiado su vida.", "DESPUÉS DEL ANÁLISIS"),
        Scene("SUNG JIN-WOO", "Bueno... supongo que todo sigue igual para mí.", "DESPUÉS DEL ANÁLISIS"),
        Scene("NARRADOR", "Ahora es el turno de Josué. Entra en la sala y coloca la mano sobre el cristal mágico.", "LECTURA DE MANÁ"),
        Scene("EXAMINADOR", "Un momento... ¡La energía está aumentando!", "LECTURA DE MANÁ"),
        Scene("NARRADOR", "El cristal se ilumina con una intensidad extraordinaria. Los examinadores no pueden creer la lectura.", "RESULTADO EXTRAORDINARIO"),
        Scene("EXAMINADOR", "¡Rango S! ¡Tenemos un cazador de rango S!", "CLASIFICACIÓN: RANGO S"),
        Scene("NARRADOR", "El informe revela afinidad con cuatro elementos: fuego, agua, aire y tierra. Otras capacidades todavía no han sido clasificadas.", "AFINIDADES ELEMENTALES"),
        Scene("JOSUÉ", "¿Rango S...? No esperaba algo así. Tendré que aprender a controlar estos poderes.", "AFINIDADES ELEMENTALES"),
        Scene("NARRADOR", "Al salir, Josué vuelve a encontrarse con Jin-Woo. Sus destinos acaban de cruzarse.", "UN NUEVO ENCUENTRO"),
        Scene("SUNG JIN-WOO", "¡Josué! ¿Cómo te fue?", "UN NUEVO ENCUENTRO"),
        Scene("JOSUÉ", "Parece que soy rango S. Todavía no entiendo muy bien qué significa.", "UN NUEVO ENCUENTRO"),
        Scene("SUNG JIN-WOO", "¡Vaya! Felicidades. Seguro que volveremos a vernos.", "UN NUEVO DESTINO"),
        Scene("NARRADOR", "FIN DE LA DEMOSTRACIÓN. Este es solo el comienzo de la historia de Josué en el mundo de los cazadores.", "FIN")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 12, 27)
        window.navigationBarColor = Color.rgb(7, 12, 27)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(14))
            setBackgroundColor(Color.rgb(7, 12, 27))
        }

        val heading = TextView(this).apply {
            text = "SOLO LEVELING  ·  JOSUÉ"
            textSize = 15f
            setTextColor(Color.rgb(145, 198, 255))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(heading, LinearLayout.LayoutParams(-1, dp(34)))

        sceneImage = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.rgb(18, 35, 61))
            contentDescription = "Ilustración de la escena"
        }
        val imageParams = LinearLayout.LayoutParams(-1, 0, 1f).apply {
            bottomMargin = dp(12)
        }
        root.addView(sceneImage, imageParams)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(Color.rgb(15, 27, 49), 18)
        }

        counter = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.rgb(130, 165, 205))
            gravity = Gravity.END
        }
        speaker = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.rgb(105, 180, 255))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, 0)
        }
        dialogue = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, dp(8), 0, dp(12))
        }
        nextButton = Button(this).apply {
            text = "CONTINUAR  ›"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(35, 112, 210), 12)
            setOnClickListener { showNext() }
        }

        panel.addView(counter)
        panel.addView(speaker)
        panel.addView(dialogue)
        panel.addView(nextButton, LinearLayout.LayoutParams(-1, dp(50)))
        root.addView(panel, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT))

        setContentView(root)
        loadIllustration()
        showScene()
    }

    private fun loadIllustration() {
        // ImageView maneja la carga del recurso; si no existe o falla, la historia sigue funcionando.
        try {
            val id = resources.getIdentifier("scene_master", "drawable", packageName)
            if (id != 0) sceneImage.setImageResource(id)
        } catch (_: Exception) {
            sceneImage.setImageDrawable(null)
            sceneImage.setBackgroundColor(Color.rgb(18, 35, 61))
        }
    }

    private fun showNext() {
        current = if (current < scenes.lastIndex) current + 1 else 0
        showScene()
    }

    private fun showScene() {
        val scene = scenes[current]
        counter.text = "ESCENA ${current + 1} / ${scenes.size}  ·  ${scene.caption}"
        speaker.text = scene.speaker
        dialogue.text = scene.text
        nextButton.text = if (current == scenes.lastIndex) "VOLVER A COMENZAR  ↻" else "CONTINUAR  ›"
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
