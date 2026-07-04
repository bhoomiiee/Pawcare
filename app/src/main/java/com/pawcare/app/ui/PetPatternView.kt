package com.pawcare.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * Custom view that draws scattered semi-transparent paw prints
 * as a decorative background pattern.
 */
class PetPatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x22FFFFFF  // white at ~13% opacity
        style = Paint.Style.FILL
    }

    // Each paw: (x%, y%, scale, rotationDeg)
    private val paws = listOf(
        floatArrayOf(0.08f, 0.06f, 0.9f, -15f),
        floatArrayOf(0.85f, 0.04f, 1.2f, 20f),
        floatArrayOf(0.70f, 0.18f, 0.7f, 35f),
        floatArrayOf(0.15f, 0.25f, 0.6f, -30f),
        floatArrayOf(0.92f, 0.40f, 1.0f, 10f),
        floatArrayOf(0.05f, 0.55f, 0.8f, 45f),
        floatArrayOf(0.55f, 0.60f, 0.65f, -20f),
        floatArrayOf(0.80f, 0.72f, 1.1f, 25f),
        floatArrayOf(0.25f, 0.80f, 0.75f, -10f),
        floatArrayOf(0.60f, 0.90f, 0.9f, 40f),
        floatArrayOf(0.40f, 0.12f, 0.55f, 15f),
        floatArrayOf(0.48f, 0.45f, 0.5f, -35f)
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val baseSize = min(w, h) * 0.07f

        paws.forEach { paw ->
            val cx = w * paw[0]
            val cy = h * paw[1]
            val scale = paw[2]
            val rot = paw[3]
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(rot)
            drawPaw(canvas, baseSize * scale)
            canvas.restore()
        }
    }

    private fun drawPaw(canvas: Canvas, size: Float) {
        val s = size

        // Main pad (large oval)
        canvas.drawOval(-s * 0.5f, -s * 0.3f, s * 0.5f, s * 0.5f, paint)

        // 4 toe beans
        val toeW = s * 0.28f
        val toeH = s * 0.22f
        // top-left
        canvas.drawOval(-s * 0.55f, -s * 0.65f, -s * 0.55f + toeW, -s * 0.65f + toeH, paint)
        // top-middle-left
        canvas.drawOval(-s * 0.2f, -s * 0.78f, -s * 0.2f + toeW, -s * 0.78f + toeH, paint)
        // top-middle-right
        canvas.drawOval(s * 0.1f, -s * 0.78f, s * 0.1f + toeW, -s * 0.78f + toeH, paint)
        // top-right
        canvas.drawOval(s * 0.38f, -s * 0.65f, s * 0.38f + toeW, -s * 0.65f + toeH, paint)
    }
}
