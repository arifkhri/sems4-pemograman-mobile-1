package com.caterlink.app.ui.keuangan

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.caterlink.app.R
import com.caterlink.app.domain.model.BulanPendapatanUi

/**
 * Grafik garis sederhana untuk tren pendapatan 6 bulan terakhir.
 */
class GrowthTrendChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data: List<BulanPendapatanUi> = emptyList()

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = ContextCompat.getColor(context, R.color.primary)
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.primary)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 36f
        color = ContextCompat.getColor(context, R.color.on_surface_variant)
    }
    private val labelActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 36f
        color = ContextCompat.getColor(context, R.color.primary)
        isFakeBoldText = true
    }

    fun setData(points: List<BulanPendapatanUi>) {
        data = points
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val padH = 24f
        val padTop = 16f
        val padBottom = 56f
        val chartW = width - padH * 2
        val chartH = height - padTop - padBottom
        val maxVal = data.maxOf { it.pendapatan }.coerceAtLeast(1L).toFloat()

        val points = data.mapIndexed { index, item ->
            val x = padH + (chartW * index / (data.size - 1).coerceAtLeast(1))
            val y = padTop + chartH - (item.pendapatan / maxVal) * chartH
            Triple(x, y, item)
        }

        // Area fill
        val fillPath = Path().apply {
            moveTo(points.first().first, padTop + chartH)
            points.forEach { (x, y, _) -> lineTo(x, y) }
            lineTo(points.last().first, padTop + chartH)
            close()
        }
        fillPaint.shader = LinearGradient(
            0f, padTop, 0f, padTop + chartH,
            intArrayOf(
                ContextCompat.getColor(context, R.color.primary_light),
                0x00FFFFFF
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, fillPaint)
        fillPaint.shader = null

        // Line
        val linePath = Path().apply {
            points.forEachIndexed { index, (x, y, _) ->
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        canvas.drawPath(linePath, linePaint)

        // Dots + labels
        points.forEach { (x, y, item) ->
            canvas.drawCircle(x, y, 10f, dotPaint)
            val paint = if (item.isCurrent) labelActivePaint else labelPaint
            val tw = paint.measureText(item.label)
            canvas.drawText(item.label, x - tw / 2, height - 12f, paint)
        }
    }
}
