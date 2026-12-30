package com.solo.josue.nuevo

import android.app.Activity
import android.os.Bundle
import android.graphics.*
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
    private lateinit var scene: SceneIllustrationView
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
        scene = SceneIllustrationView(this)
        frame.addView(scene, FrameLayout.LayoutParams(-1, -1))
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
        scene.setScene(index)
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


/** Ilustración vectorial integrada: no depende de archivos JPEG externos. */
private class SceneIllustrationView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var sceneIndex = 0
    fun setScene(value: Int) { sceneIndex = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val stage = when {
            sceneIndex < 5 -> 0
            sceneIndex < 9 -> 1
            sceneIndex < 14 -> 2
            sceneIndex < 18 -> 3
            else -> 4
        }
        val top = when(stage) { 0 -> Color.rgb(25,42,72); 1 -> Color.rgb(20,30,57); 2 -> Color.rgb(31,22,64); 3 -> Color.rgb(19,37,67); else -> Color.rgb(12,22,45) }
        val bottom = when(stage) { 0 -> Color.rgb(75,93,132); 1 -> Color.rgb(43,53,91); 2 -> Color.rgb(91,38,94); 3 -> Color.rgb(24,83,119); else -> Color.rgb(32,45,83) }
        p.shader = LinearGradient(0f,0f,0f,h,top,bottom,Shader.TileMode.CLAMP)
        canvas.drawRect(0f,0f,w,h,p); p.shader = null

        // Ventanales y ciudad de la asociación.
        p.color = Color.argb(75,8,15,35); p.style = Paint.Style.FILL
        canvas.drawRect(w*.08f,h*.10f,w*.92f,h*.70f,p)
        p.color = Color.argb(90,130,184,235); p.strokeWidth = 2f
        for(i in 0..5) { val x=w*(.12f+i*.15f); canvas.drawLine(x,h*.10f,x,h*.70f,p) }
        for(i in 0..3) { val y=h*(.18f+i*.14f); canvas.drawLine(w*.08f,y,w*.92f,y,p) }
        p.color = Color.argb(100,170,205,255)
        for(i in 0..18) {
            val x=w*((i*37%91+4)/100f); val y=h*((i*29%58+8)/100f)
            canvas.drawCircle(x,y,1.8f,p)
        }

        // Resplandor mágico cambia según el momento del despertar.
        val cx=w*.52f; val cy=h*.48f
        val glow = if(stage==2 || stage==3) Color.argb(115,88,154,255) else Color.argb(55,105,160,255)
        p.color=glow; canvas.drawCircle(cx,cy,w*.25f,p)
        p.color=Color.argb(190,160,210,255); p.style=Paint.Style.STROKE; p.strokeWidth=2.2f
        canvas.drawCircle(cx,cy,w*(if(stage==2) .22f else .14f),p)
        canvas.drawCircle(cx,cy,w*(if(stage==2) .29f else .19f),p)
        p.style=Paint.Style.FILL
        if(stage>=2) {
            p.color=Color.argb(220,110,205,255)
            for(i in 0..11) {
                val a=i*Math.PI/6.0
                val x=cx+ kotlin.math.cos(a).toFloat()*w*.25f
                val y=cy+ kotlin.math.sin(a).toFloat()*w*.25f
                canvas.drawCircle(x,y,4f,p)
            }
        }

        // Suelo y siluetas de la sala.
        p.color=Color.argb(150,5,10,25)
        canvas.drawRect(0f,h*.77f,w,h,p)
        p.color=Color.argb(120,155,190,235); p.strokeWidth=2f
        canvas.drawLine(0f,h*.77f,w,h*.77f,p)
        for(i in 0..7) canvas.drawLine(w*(i/8f),h*.77f,w*(i/8f),h,p)

        drawHunter(canvas,w*.34f,h*.78f,w*.30f, if(stage==0) Color.rgb(119,91,100) else Color.rgb(31,39,62), false)
        drawHunter(canvas,w*.68f,h*.78f,w*.32f, Color.rgb(17,25,45), true)

        if(stage==2 || stage==3) {
            p.color=Color.argb(180,100,190,255); p.strokeWidth=3f; p.style=Paint.Style.STROKE
            val path=Path().apply { moveTo(cx,h*.18f); lineTo(w*.42f,h*.39f); lineTo(cx,h*.33f); lineTo(w*.61f,h*.40f); close() }
            canvas.drawPath(path,p); p.style=Paint.Style.FILL
        }
        if(stage==4) {
            p.color=Color.argb(210,130,190,255); p.textAlign=Paint.Align.CENTER; p.textSize=w*.055f; p.typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD)
            canvas.drawText("UNA NUEVA HISTORIA",w*.5f,h*.16f,p)
        }
    }

    private fun drawHunter(c:Canvas, centerX:Float, baseY:Float, scale:Float, coat:Int, darkHair:Boolean) {
        val headY=baseY-scale*.73f
        p.style=Paint.Style.FILL
        p.color=Color.rgb(224,190,169)
        c.drawOval(centerX-scale*.18f,headY-scale*.20f,centerX+scale*.18f,headY+scale*.22f,p)
        p.color=if(darkHair) Color.rgb(12,16,29) else Color.rgb(92,55,49)
        val hair=Path().apply {
            moveTo(centerX-scale*.20f,headY-scale*.02f)
            lineTo(centerX-scale*.22f,headY-scale*.28f)
            lineTo(centerX-scale*.06f,headY-scale*.42f)
            lineTo(centerX+scale*.02f,headY-scale*.30f)
            lineTo(centerX+scale*.18f,headY-scale*.39f)
            lineTo(centerX+scale*.24f,headY-scale*.12f)
            lineTo(centerX+scale*.19f,headY+scale*.08f)
            lineTo(centerX+scale*.08f,headY-scale*.08f)
            lineTo(centerX-scale*.12f,headY+scale*.04f)
            close()
        }
        c.drawPath(hair,p)
        p.color=Color.rgb(24,31,50)
        c.drawOval(centerX-scale*.055f,headY-scale*.01f,centerX-scale*.01f,headY+scale*.025f,p)
        c.drawOval(centerX+scale*.025f,headY-scale*.01f,centerX+scale*.07f,headY+scale*.025f,p)
        p.color=coat
        val body=Path().apply {
            moveTo(centerX-scale*.15f,headY+scale*.16f)
            lineTo(centerX-scale*.32f,baseY)
            lineTo(centerX+scale*.32f,baseY)
            lineTo(centerX+scale*.15f,headY+scale*.16f)
            close()
        }
        c.drawPath(body,p)
        p.color=Color.argb(180,180,205,245); p.strokeWidth=2f
        c.drawLine(centerX,headY+scale*.20f,centerX,baseY-scale*.04f,p)
    }
}
