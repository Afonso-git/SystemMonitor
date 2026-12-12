package com.example.systemmonitor.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import com.google.android.material.R as MaterialR

/**
 * Minimal line graph for percentages (0-100). Draws the last [capacity] samples from left to
 * right, so a full minute of one-second samples fills the width.
 */
class LineGraphView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    var capacity: Int = 60

    private var values: List<Int> = emptyList()
    private val path = Path()

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        strokeJoin = Paint.Join.ROUND
        color = themeColor(MaterialR.attr.colorSecondary)
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = themeColor(android.R.attr.textColorSecondary)
        alpha = 60
    }

    fun setValues(newValues: List<Int>) {
        values = newValues
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val w = (width - paddingLeft - paddingRight).toFloat()
        val h = (height - paddingTop - paddingBottom).toFloat()
        if (w <= 0 || h <= 0) return

        // Grid at 0%, 50% and 100%
        for (fraction in floatArrayOf(0f, 0.5f, 1f)) {
            val y = top + h * fraction
            canvas.drawLine(left, y, left + w, y, gridPaint)
        }
        if (values.size < 2) return

        val step = w / (capacity - 1).coerceAtLeast(1)
        // Newest sample on the right edge
        val startX = left + w - step * (values.size - 1)
        path.reset()
        values.forEachIndexed { i, v ->
            val x = startX + step * i
            val y = top + h * (1f - v / 100f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, linePaint)
    }

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun themeColor(attr: Int): Int {
        val typed = TypedValue()
        context.theme.resolveAttribute(attr, typed, true)
        return if (typed.resourceId != 0) context.getColor(typed.resourceId) else typed.data
    }
}
