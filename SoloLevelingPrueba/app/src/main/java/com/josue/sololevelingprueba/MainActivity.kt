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
        private val p=Paint(3)
        private fun rect(c:Canvas,color:Int,l:Float,t:Float,r:Float,b:Float){p.color=color;c.drawRect(l,t,r,b,p)}
        private fun circle(c:Canvas,color:Int,x:Float,y:Float,r:Float){p.color=color;c.drawCircle(x,y,r,p)}
        override fun onDraw(c:Canvas){
            super.onDraw(c); val w=width.toFloat(); val h=height.toFloat()
            val sky= when(scene){0->0xff18263d.toInt();1->0xff101a2c.toInt();2->0xff10182c.toInt();else->0xff182239.toInt()}
            c.drawColor(sky)
            // illuminated association hall / evaluation chamber
            for(i in 0..7){ val x=i*w/7; rect(c,0xff263951.toInt(),x,0f,x+3f,h*.68f) }
            rect(c,0xff344b64.toInt(),0f,h*.67f,w,h*.70f)
            if(scene==0){
                rect(c,0xff263c55.toInt(),w*.12f,h*.12f,w*.88f,h*.68f)
                rect(c,0xff9ab6ce.toInt(),w*.20f,h*.18f,w*.80f,h*.21f)
                p.color=0xffd8e8f5.toInt(); p.textSize=h*.09f; p.typeface=Typeface.DEFAULT_BOLD
                c.drawText("ASOCIACIÓN DE CAZADORES",w*.25f,h*.17f,p)
                drawPerson(c,w*.50f,h*.53f,1.1f)
            } else if(scene==1){
                rect(c,0xff26394d.toInt(),w*.08f,h*.15f,w*.92f,h*.65f)
                for(i in 0..4) drawPerson(c,w*(.18f+i*.16f),h*.58f,.72f)
                drawPerson(c,w*.52f,h*.55f,1.0f)
            } else if(scene==2){
                rect(c,0xff263b55.toInt(),w*.40f,h*.15f,w*.60f,h*.66f)
                p.color=0xff58bfff.toInt(); p.setShadowLayer(28f,0f,0f,0xff279dff.toInt())
                c.drawCircle(w*.50f,h*.39f,h*.16f,p); p.clearShadowLayer()
                circle(c,0xffd5f5ff.toInt(),w*.50f,h*.39f,h*.105f)
                drawPerson(c,w*.27f,h*.62f,.85f); drawPerson(c,w*.73f,h*.62f,.85f)
            } else {
                rect(c,0xff263b55.toInt(),w*.12f,h*.15f,w*.88f,h*.65f)
                rect(c,0xffb3c8dc.toInt(),w*.39f,h*.22f,w*.61f,h*.28f)
                p.color=0xff142236.toInt(); p.textSize=h*.055f; c.drawText("REGISTRO DE EVALUACIÓN",w*.405f,h*.255f,p)
                drawPerson(c,w*.35f,h*.60f,.8f); drawPerson(c,w*.67f,h*.60f,.8f)
            }
            // cinematic foreground gradient
            p.shader=LinearGradient(0f,h*.70f,0f,h,0x00000000,0x99000000,Shader.TileMode.CLAMP); c.drawRect(0f,h*.70f,w,h,p); p.shader=null
        }
        private fun drawPerson(c:Canvas,x:Float,base:Float,s:Float){
            val head=height*.075f*s; val body=height*.23f*s
            rect(c,0xff101725.toInt(),x-head*.65f,base-head*.5f,x+head*.65f,base+body)
            circle(c,0xffd3b6a2.toInt(),x,base-head,head)
            // Jin-Woo's recognizable dark swept hair and long coat silhouette
            p.color=0xff080d18.toInt(); c.drawOval(x-head*1.15f,base-head*1.9f,x+head*.9f,base-head*.45f,p)
            p.color=0xff243a58.toInt(); c.drawRect(x-head*.95f,base-head*.1f,x+head*.95f,base+body,p)
            rect(c,0xff080d18.toInt(),x-head*.9f,base+body*.72f,x-head*.15f,base+body*1.55f)
            rect(c,0xff080d18.toInt(),x+head*.15f,base+body*.72f,x+head*.9f,base+body*1.55f)
        }
    }
}
