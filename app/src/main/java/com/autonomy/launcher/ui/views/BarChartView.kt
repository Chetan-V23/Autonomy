package com.autonomy.launcher.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.autonomy.launcher.R

class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data: List<Pair<String, Int>> = emptyList()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.on_surface)
        textSize = resources.displayMetrics.scaledDensity * 12
        textAlign = Paint.Align.CENTER
    }

    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.outline_variant)
        strokeWidth = resources.displayMetrics.density * 1
        style = Paint.Style.STROKE
    }

    fun setData(newData: List<Pair<String, Int>>) {
        this.data = newData
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (data.isEmpty()) {
            // Draw "No data yet" text in center
            val text = "No data yet"
            val x = width / 2f
            val y = height / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(text, x, y, textPaint)
            return
        }

        val paddingLeft = paddingLeft.toFloat() + resources.displayMetrics.density * 16
        val paddingRight = paddingRight.toFloat() + resources.displayMetrics.density * 16
        val paddingTop = paddingTop.toFloat() + resources.displayMetrics.density * 24
        val paddingBottom = paddingBottom.toFloat() + resources.displayMetrics.density * 24

        val chartWidth = width.toFloat() - paddingLeft - paddingRight
        val chartHeight = height.toFloat() - paddingTop - paddingBottom

        // Draw baseline (x-axis)
        val yBaseline = height.toFloat() - paddingBottom
        canvas.drawLine(paddingLeft, yBaseline, paddingLeft + chartWidth, yBaseline, axisPaint)

        val numBars = data.size
        val barSpacing = chartWidth / numBars
        val barWidth = barSpacing * 0.6f

        val maxVal = data.maxOfOrNull { it.second } ?: 0
        // Avoid division by zero if maxVal is 0
        val scale = if (maxVal > 0) chartHeight / maxVal else 0f

        for (i in 0 until numBars) {
            val item = data[i]
            val label = item.first
            val value = item.second

            val xCenter = paddingLeft + (i * barSpacing) + (barSpacing / 2f)
            val left = xCenter - (barWidth / 2f)
            val right = xCenter + (barWidth / 2f)

            // Draw bar
            if (value > 0) {
                val top = yBaseline - (value * scale)
                val rect = RectF(left, top, right, yBaseline)
                val rx = resources.displayMetrics.density * 4
                canvas.drawRoundRect(rect, rx, rx, barPaint)

                // Draw count above bar
                val countText = value.toString()
                canvas.drawText(countText, xCenter, top - (resources.displayMetrics.density * 4), textPaint)
            }

            // Draw x-axis label below baseline (using single letter or short day)
            // If the label is longer, e.g. "Mon", we can just display it. Let's slice to 1st char if we want,
            // but short names (like "Mon") look great and fit comfortably. Let's use the first letter to match mockup closely
            val displayLabel = if (label.isNotEmpty()) label.substring(0, 1) else ""
            canvas.drawText(displayLabel, xCenter, yBaseline + (resources.displayMetrics.density * 16), textPaint)
        }
    }
}
