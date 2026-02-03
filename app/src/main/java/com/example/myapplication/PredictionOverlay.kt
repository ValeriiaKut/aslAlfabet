package com.example.myapplication

import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import android.content.Context
import android.view.View
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

class PredictionOverlay(context: Context) : View(context) {

    var predictions: FloatArray = FloatArray(0)
        set(value) {
            field = value
            invalidate() // перерисовка
        }

    // Додаємо змінну для букви
    var currentLetter: String = ""
        set(value) {
            field = value
            invalidate()
        }

    private val paint = Paint().apply {
        color = Color.Red.toArgb()
        strokeWidth = 8f
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = Color.White.toArgb()
        textSize = 80f
        isFakeBoldText = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = width.coerceAtMost(height)
        val scaleX = width / 96f
        val scaleY = height / 96f

        // Малюємо точки
        for (i in 0 until predictions.size step 2) {
            if (i + 1 >= predictions.size) break  // <-- додаємо перевірку
            val x = predictions[i] * scaleX
            val y = predictions[i + 1] * scaleY
            canvas.drawCircle(x, y, 8f, paint)
        }


        // Малюємо букву зверху
        if (currentLetter.isNotEmpty()) {
            canvas.drawText(currentLetter, 20f, 100f, textPaint)
        }
    }
}
