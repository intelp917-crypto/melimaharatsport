package ir.ac.nmk.tarbiatbadani.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreenMid
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class ChartPoint(val label: String, val value: Float)

private fun labelPaint(color: Color, size: Float = 10f): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    this.color = color.toArgb()
    textSize = size * 3f
    textAlign = Paint.Align.CENTER
}

@Composable
fun LineChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    color: Color = SportGreenMid,
    unit: String = "",
) {
    if (points.size < 2) {
        EmptyChartHint(modifier)
        return
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val dotColor = MaterialTheme.colorScheme.surface
    Canvas(
        modifier
            .fillMaxWidth()
            .height(190.dp),
    ) {
        val leftPad = 36f
        val bottomPad = 40f
        val topPad = 16f
        val rightPad = 16f
        val chartWidth = size.width - leftPad - rightPad
        val chartHeight = size.height - topPad - bottomPad
        val values = points.map { it.value }
        val rawMin = values.minOrNull() ?: 0f
        val rawMax = values.maxOrNull() ?: 1f
        val span = max(rawMax - rawMin, 0.1f)
        val minValue = rawMin - span * 0.15f
        val maxValue = rawMax + span * 0.15f

        val paint = labelPaint(textColor, 9f)
        for (i in 0..3) {
            val y = topPad + chartHeight * i / 3f
            drawLine(gridColor, Offset(leftPad, y), Offset(size.width - rightPad, y), 1.5f)
            val value = maxValue - (maxValue - minValue) * i / 3f
            drawContext.canvas.nativeCanvas.drawText(
                String.format(java.util.Locale.US, "%.1f", value),
                leftPad / 2f, y + 10f, paint,
            )
        }

        fun pointAt(index: Int): Offset {
            val x = leftPad + chartWidth * index / (points.size - 1).toFloat()
            val ratio = (points[index].value - minValue) / (maxValue - minValue)
            val y = topPad + chartHeight * (1f - ratio)
            return Offset(x, y)
        }

        val path = Path()
        points.indices.forEach { index ->
            val offset = pointAt(index)
            if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
        }
        drawPath(path, color, style = Stroke(width = 3f))
        points.indices.forEach { index ->
            val offset = pointAt(index)
            drawCircle(color, radius = 5f, center = offset)
            drawCircle(dotColor, radius = 2f, center = offset)
        }
        drawLine(
            gridColor, Offset(leftPad, size.height - bottomPad),
            Offset(size.width - rightPad, size.height - bottomPad), 2f,
        )

        // برچسب تاریخ‌ها (اول، وسط، آخر)
        val labelIndices = listOf(0, points.size / 2, points.size - 1).distinct()
        drawContext.canvas.nativeCanvas.drawText(
            "${points.last().value} $unit",
            size.width - rightPad, topPad + 4f, labelPaint(color, 10f),
        )
        labelIndices.forEach { index ->
            val offset = pointAt(index)
            drawContext.canvas.nativeCanvas.drawText(
                points[index].label,
                offset.x.coerceIn(leftPad, size.width - rightPad),
                size.height - bottomPad + 24f, paint,
            )
        }
    }
}

@Composable
fun BarChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    color: Color = SportGreenMid,
) {
    if (points.isEmpty()) {
        EmptyChartHint(modifier)
        return
    }
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        val bottomPad = 44f
        val topPad = 24f
        val chartHeight = size.height - topPad - bottomPad
        val barSpace = size.width / points.size
        val barWidth = min(barSpace * 0.5f, 42f)
        val maxValue = max(points.maxOf { it.value }, 1f)
        val paint = labelPaint(textColor, 8f)
        drawLine(
            gridColor, Offset(0f, size.height - bottomPad),
            Offset(size.width, size.height - bottomPad), 2f,
        )
        points.forEachIndexed { index, point ->
            val barHeight = chartHeight * (point.value / maxValue).coerceIn(0f, 1f)
            val x = barSpace * index + (barSpace - barWidth) / 2f
            val y = size.height - bottomPad - barHeight
            drawRect(
                color = if (index % 2 == 0) color else color.copy(alpha = 0.72f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
            )
            drawContext.canvas.nativeCanvas.drawText(
                point.value.toInt().toString(), x + barWidth / 2f, y - 8f, paint,
            )
            drawContext.canvas.nativeCanvas.drawText(
                point.label, x + barWidth / 2f, size.height - bottomPad + 22f,
                labelPaint(textColor, 8f),
            )
        }
    }
}

@Composable
fun RadarChart(
    labels: List<String>,
    values: List<Int>,
    modifier: Modifier = Modifier,
    color: Color = SportGreenMid,
) {
    if (labels.isEmpty() || values.isEmpty()) {
        EmptyChartHint(modifier)
        return
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = SportOrange
    Canvas(
        modifier
            .fillMaxWidth()
            .height(280.dp),
    ) {
        val center = Offset(size.width / 2f, size.height / 2f + 4f)
        val radius = min(size.width, size.height) / 2f - 52f
        val count = labels.size
        val step = (2 * Math.PI / count).toFloat()

        fun vertex(index: Int, ratio: Float): Offset {
            val angle = -Math.PI / 2 + step * index
            return Offset(
                center.x + cos(angle).toFloat() * radius * ratio,
                center.y + sin(angle).toFloat() * radius * ratio,
            )
        }

        // حلقه‌های شبکه
        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ring ->
            val path = Path()
            for (i in 0 until count) {
                val v = vertex(i, ring)
                if (i == 0) path.moveTo(v.x, v.y) else path.lineTo(v.x, v.y)
            }
            path.close()
            drawPath(path, gridColor, style = Stroke(width = 1.5f))
        }
        for (i in 0 until count) {
            drawLine(gridColor, center, vertex(i, 1f), 1f)
        }

        // چندضلعی داده‌ها
        val dataPath = Path()
        for (i in 0 until count) {
            val ratio = (values.getOrElse(i) { 0 } / 100f).coerceIn(0f, 1f)
            val v = vertex(i, ratio)
            if (i == 0) dataPath.moveTo(v.x, v.y) else dataPath.lineTo(v.x, v.y)
        }
        dataPath.close()
        drawPath(dataPath, color.copy(alpha = 0.28f))
        drawPath(dataPath, color, style = Stroke(width = 3f))

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 30f
            this.color = textColor.toArgb()
            textAlign = Paint.Align.CENTER
        }
        val valuePaint = Paint(labelPaint).apply {
            textSize = 24f
            this.color = color.toArgb()
        }
        for (i in 0 until count) {
            val ratio = (values.getOrElse(i) { 0 } / 100f).coerceIn(0f, 1f)
            drawCircle(accent, 5f, vertex(i, ratio))
            val labelVertex = vertex(i, 1.22f)
            drawContext.canvas.nativeCanvas.drawText(
                labels[i], labelVertex.x, labelVertex.y + 10f, labelPaint,
            )
            drawContext.canvas.nativeCanvas.drawText(
                "${values.getOrElse(i) { 0 }}", labelVertex.x, labelVertex.y + 42f, valuePaint,
            )
        }
    }
}

@Composable
private fun EmptyChartHint(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        androidx.compose.material3.Text(
            "داده‌ی کافی برای نمایش نمودار ثبت نشده است.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
        )
    }
}
