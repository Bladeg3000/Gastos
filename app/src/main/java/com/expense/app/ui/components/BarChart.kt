package com.expense.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp

data class BarData(val label: String, val value: Float)

@Composable
fun SimpleBarChart(
    data: List<BarData>,
    modifier: Modifier = Modifier,
    barColor: Color = Color(0xFF6750A4)
) {
    if (data.isEmpty()) {
        Text(
            text = "No data",
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier
        )
        return
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(start = 40.dp, end = 16.dp)
    ) {
        val maxVal = data.maxOf { it.value }.toFloat()
        if (maxVal <= 0f) return@Canvas

        val chartWidth = size.width
        val chartHeight = size.height - 40f
        val barWidth = (chartWidth / data.size) * 0.6f
        val gap = (chartWidth / data.size) * 0.4f

        data.forEachIndexed { index, barData ->
            val barHeight = (barData.value / maxVal) * chartHeight
            val x = index * (barWidth + gap) + gap / 2

            drawRect(
                color = barColor,
                topLeft = Offset(x, chartHeight - barHeight),
                size = Size(barWidth, barHeight)
            )

            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    textSize = 24f
                    color = android.graphics.Color.GRAY
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawText(
                    barData.label.take(3),
                    x + barWidth / 2,
                    chartHeight + 30f,
                    paint
                )
            }
        }
    }
}
