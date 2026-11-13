package com.verityapps.cryptowalletapp.presentation.home

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.presentation.common.Trend
import java.time.Instant

data class HomeUiState(
    val user: UserUi? = null,
    val markets: List<MarketItemUi> = emptyList(),
    val marketStatus: MarketStatus = MarketStatus.Loading,
)

data class UserUi(
    val initial: String,
    val displayName: String,
)

data class MarketItemUi(
    val coin: Coin,
    val name: String,
    val symbol: String,
    val price: String,
    val change: String,
    val trend: Trend,
    val sparkline: List<Float>,
)

sealed interface MarketStatus {
    data object Loading : MarketStatus
    data object Live : MarketStatus
    data class Cached(val lastUpdated: Instant?) : MarketStatus
}
