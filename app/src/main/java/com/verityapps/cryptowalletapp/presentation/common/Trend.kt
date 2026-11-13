package com.verityapps.cryptowalletapp.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import java.math.BigDecimal

enum class Trend { UP, DOWN, FLAT }

fun BigDecimal.toTrend(): Trend = when (signum()) {
    1 -> Trend.UP
    -1 -> Trend.DOWN
    else -> Trend.FLAT
}

@Composable
@ReadOnlyComposable
fun Trend.color(): Color = when (this) {
    Trend.UP -> CoinlyTheme.extendedColors.positive
    Trend.DOWN -> CoinlyTheme.extendedColors.negative
    Trend.FLAT -> MaterialTheme.colorScheme.onSurfaceVariant
}

/** Spoken form of a change, e.g. "up 2.4%", so direction never depends on color alone. */
@Composable
fun Trend.describe(value: String): String = when (this) {
    Trend.UP -> stringResource(R.string.change_up, value)
    Trend.DOWN -> stringResource(R.string.change_down, value)
    Trend.FLAT -> stringResource(R.string.change_flat, value)
}

/** Shows a change with an arrow as well as color, e.g. "▲ 2.4%". */
@Composable
fun ChangeIndicator(
    value: String,
    trend: Trend,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = trend.color(),
) {
    val description = trend.describe(value)
    Row(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
        val arrow = when (trend) {
            Trend.UP -> "▲ "
            Trend.DOWN -> "▼ "
            Trend.FLAT -> ""
        }
        Text(text = arrow + value, style = style, color = color)
    }
}
