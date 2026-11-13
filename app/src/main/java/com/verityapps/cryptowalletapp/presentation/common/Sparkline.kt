package com.verityapps.cryptowalletapp.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

/** Decorative mini chart; the change next to it carries the information for TalkBack. */
@Composable
fun Sparkline(
    points: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val strokeWidth = 2.dp.toPx()
        val top = strokeWidth / 2
        val drawHeight = size.height - strokeWidth
        val min = points.minOrNull() ?: 0f
        val max = points.maxOrNull() ?: 0f
        val span = max - min
        fun yFor(value: Float) = if (span == 0f) size.height / 2 else top + drawHeight * (1 - (value - min) / span)

        val path = Path()
        if (points.size < 2) {
            path.moveTo(0f, size.height / 2)
            path.lineTo(size.width, size.height / 2)
        } else {
            val stepX = size.width / (points.size - 1)
            points.forEachIndexed { index, value ->
                val x = index * stepX
                if (index == 0) path.moveTo(x, yFor(value)) else path.lineTo(x, yFor(value))
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
