package com.verityapps.cryptowalletapp.presentation.coindetail

import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.presentation.common.Trend
import java.time.Instant

data class CoinDetailUiState(
    val coin: Coin,
    val price: String? = null,
    val selectedRange: ChartRange = ChartRange.WEEK,
    /** Change over the selected range, e.g. "$1,572.30 · 2.4%"; direction is in [rangeTrend]. */
    val rangeChange: String? = null,
    val rangeTrend: Trend = Trend.FLAT,
    val chart: List<ChartPointUi> = emptyList(),
    val chartSummary: ChartSummaryUi? = null,
    val isFavorite: Boolean = false,
    val position: PositionUi? = null,
    val canTrade: Boolean = false,
    val canSell: Boolean = false,
)

data class ChartPointUi(
    val timestamp: Instant,
    val price: Float,
    val priceLabel: String,
)

/** Spoken summary of the chart for TalkBack, which can't scrub through it. */
data class ChartSummaryUi(
    val start: String,
    val end: String,
    val low: String,
    val high: String,
)

data class PositionUi(
    val holdings: String,
    val value: String,
    val averageBuyPrice: String?,
    val profitLoss: String?,
    val profitTrend: Trend,
)

sealed interface CoinDetailUiEvent {
    data class RangeSelected(val range: ChartRange) : CoinDetailUiEvent
    data object FavoriteToggled : CoinDetailUiEvent
}
