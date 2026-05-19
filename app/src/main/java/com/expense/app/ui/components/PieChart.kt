package com.expense.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class PieSlice(val label: String, val value: Float, val color: Color)

@Composable
fun DonutChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 50f
) {
    if (slices.isEmpty()) {
        Text(
            text = "No data",
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier
        )
        return
    }

    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    val chartColors = listOf(
        Color(0xFF6750A4), Color(0xFFB3261E), Color(0xFF2196F3),
        Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFF9C27B0),
        Color(0xFF00BCD4), Color(0xFF795548), Color(0xFF607D8B),
        Color(0xFFE91E63), Color(0xFFCDDC39), Color(0xFFFF5722)
    )

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            val canvasSize = size.minDimension
            val topLeft = Offset(
                (size.width - canvasSize) / 2,
                (size.height - canvasSize) / 2
            )
            val arcSize = Size(canvasSize, canvasSize)

            var startAngle = -90f
            slices.forEachIndexed { index, slice ->
                val sweepAngle = if (total > 0) (slice.value / total) * 360f else 0f
                val color = chartColors[index % chartColors.size]
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweepAngle
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        slices.forEachIndexed { index, slice ->
            val color = chartColors[index % chartColors.size]
            val percentage = if (total > 0) ((slice.value / total) * 100).toInt() else 0
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawCircle(color = color)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${slice.label}: $percentage%",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
