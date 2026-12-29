package com.lectordialogos

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.util.DisplayMetrics
import android.widget.Toast
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class RegionSelectorView(context: Context, private val onDone: () -> Unit) : View(context) {
    private val shade = Paint().apply { color = 0x99000000.toInt() }
    private val outline = Paint().apply { color = Color.YELLOW; style = Paint.Style.STROKE; strokeWidth = 5f }
    private val fill = Paint().apply { color = 0x3322cc55 }
    private val label = Paint().apply { color = Color.WHITE; textSize = 38f; textAlign = Paint.Align.CENTER }
    private var startX = 0f; private var startY = 0f; private var endX = 0f; private var endY = 0f

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), shade)
        canvas.drawText("Arrastra sobre los diálogos", width / 2f, 90f, label)
        if (endX != startX || endY != startY) {
            val rect = RectF(min(startX, endX), min(startY, endY), max(startX, endX), max(startY, endY))
            canvas.drawRect(rect, fill); canvas.drawRect(rect, outline)
        }
        canvas.drawText("Suelta para guardar la zona", width / 2f, height - 65f, label)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> { startX = event.x; startY = event.y; endX = startX; endY = startY; invalidate(); return true }
            MotionEvent.ACTION_MOVE -> { endX = event.x; endY = event.y; invalidate(); return true }
            MotionEvent.ACTION_UP -> {
                endX = event.x; endY = event.y
                if (abs(endX - startX) < 40 || abs(endY - startY) < 30) {
                    Toast.makeText(context, "Zona demasiado pequeña. Inténtalo otra vez.", Toast.LENGTH_SHORT).show()
                    invalidate(); return true
                }
                val origin = IntArray(2)
                getLocationOnScreen(origin)
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
                val screenWidth = metrics.widthPixels.coerceAtLeast(1)
                val screenHeight = metrics.heightPixels.coerceAtLeast(1)
                val absoluteLeft = origin[0] + min(startX, endX)
                val absoluteTop = origin[1] + min(startY, endY)
                val absoluteRight = origin[0] + max(startX, endX)
                val absoluteBottom = origin[1] + max(startY, endY)
                val left = (absoluteLeft / screenWidth * 10000f).toInt().coerceIn(0, 9999)
                val top = (absoluteTop / screenHeight * 10000f).toInt().coerceIn(0, 9999)
                val right = (absoluteRight / screenWidth * 10000f).toInt().coerceIn(left + 1, 10000)
                val bottom = (absoluteBottom / screenHeight * 10000f).toInt().coerceIn(top + 1, 10000)
                context.getSharedPreferences("reader", Context.MODE_PRIVATE).edit()
                    .putInt("left", left).putInt("top", top).putInt("right", right).putInt("bottom", bottom)
                    .putBoolean("normalizedRegion", true).apply()
                Toast.makeText(context, "Zona guardada.", Toast.LENGTH_SHORT).show()
                context.startService(Intent(context, CaptureService::class.java).setAction(CaptureService.ACTION_REGION_UPDATED))
                onDone(); return true
            }
        }
        return true
    }
}
