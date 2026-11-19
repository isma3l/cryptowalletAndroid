package com.verityapps.cryptowalletapp.presentation.coindetail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import java.time.Instant

/**
 * Smooth line chart with a gradient fill. Tapping or dragging selects the nearest point and
 * shows its price and time. [selectionKey] clears the selection, e.g. when the range changes;
 * live price updates keep it.
 */
@Composable
fun PriceChart(
    points: List<ChartPointUi>,
    lineColor: Color,
    formatTime: (Instant) -> String,
    description: String,
    selectionKey: Any,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(selectionKey) { mutableStateOf<Int?>(null) }
    val currentPoints by rememberUpdatedState(points)
    val textMeasurer = rememberTextMeasurer()
    val tooltipColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tooltipTitle = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurface)
    val tooltipBody = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val background = MaterialTheme.colorScheme.background
    val guideColor = MaterialTheme.colorScheme.outline

    fun selectAt(x: Float, width: Float) {
        val count = currentPoints.size
        if (count < 2 || width <= 0f) return
        selectedIndex = ((x / width) * (count - 1)).toInt().coerceIn(0, count - 1)
    }

    Canvas(
        modifier = modifier
            .semantics { contentDescription = description }
            .pointerInput(selectionKey) {
                detectTapGestures { offset -> selectAt(offset.x, size.width.toFloat()) }
            }
            .pointerInput(selectionKey) {
                detectHorizontalDragGestures(
                    onDragStart = { offset -> selectAt(offset.x, size.width.toFloat()) },
                    onHorizontalDrag = { change, _ -> selectAt(change.position.x, size.width.toFloat()) },
                )
            },
    ) {
        if (points.size < 2) return@Canvas
        val topInset = TOOLTIP_SPACE.toPx()
        val bottomInset = 4.dp.toPx()
        val chartHeight = size.height - topInset - bottomInset
        val min = points.minOf { it.price }
        val max = points.maxOf { it.price }
        val span = (max - min).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (points.size - 1)
        val offsets = points.mapIndexed { index, point ->
            val y = if (max == min) topInset + chartHeight / 2 else topInset + chartHeight * (1 - (point.price - min) / span)
            Offset(index * stepX, y)
        }

        val line = smoothPath(offsets)
        val fill = Path().apply {
            addPath(line)
            lineTo(offsets.last().x, size.height)
            lineTo(offsets.first().x, size.height)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.35f), lineColor.copy(alpha = 0f)),
                startY = topInset,
                endY = size.height,
            ),
        )
        drawPath(
            path = line,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val index = selectedIndex?.takeIf { it in points.indices } ?: return@Canvas
        val selected = offsets[index]
        drawLine(
            color = guideColor,
            start = Offset(selected.x, selected.y),
            end = Offset(selected.x, size.height),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
        )
        drawCircle(color = background, radius = 7.dp.toPx(), center = selected)
        drawCircle(color = lineColor, radius = 7.dp.toPx(), center = selected, style = Stroke(width = 3.dp.toPx()))
        drawTooltip(
            textMeasurer = textMeasurer,
            anchor = selected,
            title = points[index].priceLabel,
            subtitle = formatTime(points[index].timestamp),
            titleStyle = tooltipTitle,
            subtitleStyle = tooltipBody,
            color = tooltipColor,
        )
    }
}

/** Cubic segments with horizontal tangents: smooth, and never overshoots the real prices. */
private fun smoothPath(points: List<Offset>): Path = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        val previous = points[i - 1]
        val current = points[i]
        val midX = (previous.x + current.x) / 2
        cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
    }
}

private fun DrawScope.drawTooltip(
    textMeasurer: TextMeasurer,
    anchor: Offset,
    title: String,
    subtitle: String,
    titleStyle: TextStyle,
    subtitleStyle: TextStyle,
    color: Color,
) {
    val titleLayout = textMeasurer.measure(title, titleStyle)
    val subtitleLayout = textMeasurer.measure(subtitle, subtitleStyle)
    val padding = 8.dp.toPx()
    val boxWidth = maxOf(titleLayout.size.width, subtitleLayout.size.width) + padding * 2
    val boxHeight = titleLayout.size.height + subtitleLayout.size.height + padding * 2
    val left = (anchor.x - boxWidth / 2).coerceIn(0f, (size.width - boxWidth).coerceAtLeast(0f))
    val top = (anchor.y - boxHeight - 14.dp.toPx()).coerceAtLeast(0f)

    drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(boxWidth, boxHeight),
        cornerRadius = CornerRadius(8.dp.toPx()),
    )
    drawText(
        textLayoutResult = titleLayout,
        topLeft = Offset(left + (boxWidth - titleLayout.size.width) / 2, top + padding),
    )
    drawText(
        textLayoutResult = subtitleLayout,
        topLeft = Offset(left + (boxWidth - subtitleLayout.size.width) / 2, top + padding + titleLayout.size.height),
    )
}

private val TOOLTIP_SPACE = 64.dp
