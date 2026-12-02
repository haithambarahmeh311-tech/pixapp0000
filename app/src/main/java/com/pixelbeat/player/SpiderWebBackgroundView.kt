package com.pixelbeat.player

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Draws a subtle, crisp dark-theme spider web across the entire app background
 * while preserving high contrast for the LED matrix, album art, and controls.
 */
class SpiderWebBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val spokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#212532")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B1E29")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val arcPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawColor(Color.parseColor("#0A0A0D"))

        val density = resources.displayMetrics.density
        spokePaint.strokeWidth = 1.4f * density
        arcPaint.strokeWidth = 1.2f * density

        // Anchor the web slightly right of the LED matrix so spokes sweep across the whole screen
        val originX = w * 0.48f
        val originY = h * 0.42f
        val maxRadius = hypot(w, h) * 0.85f

        val spokeCount = 14
        val ringCount = 7
        val ringStep = maxRadius / ringCount

        // Draw radial spokes
        val angles = DoubleArray(spokeCount)
        for (i in 0 until spokeCount) {
            val angle = (2.0 * Math.PI * i) / spokeCount - 0.18
            angles[i] = angle
            val endX = originX + (cos(angle) * maxRadius).toFloat()
            val endY = originY + (sin(angle) * maxRadius).toFloat()
            canvas.drawLine(originX, originY, endX, endY, spokePaint)
        }

        // Draw inward-curving catenary silk arcs between adjacent spokes
        for (ring in 1..ringCount) {
            val r = ring * ringStep
            val sagFactor = 0.86f
            for (i in 0 until spokeCount) {
                val a1 = angles[i]
                val a2 = angles[(i + 1) % spokeCount]

                val x1 = originX + (cos(a1) * r).toFloat()
                val y1 = originY + (sin(a1) * r).toFloat()
                val x2 = originX + (cos(a2) * r).toFloat()
                val y2 = originY + (sin(a2) * r).toFloat()

                val midAngle = if (i == spokeCount - 1) {
                    (a1 + (a2 + 2.0 * Math.PI)) / 2.0
                } else {
                    (a1 + a2) / 2.0
                }
                val ctrlX = originX + (cos(midAngle) * (r * sagFactor)).toFloat()
                val ctrlY = originY + (sin(midAngle) * (r * sagFactor)).toFloat()

                arcPath.reset()
                arcPath.moveTo(x1, y1)
                arcPath.quadTo(ctrlX, ctrlY, x2, y2)
                canvas.drawPath(arcPath, arcPaint)
            }
        }
    }
}
