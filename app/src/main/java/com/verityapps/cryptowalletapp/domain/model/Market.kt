package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.time.Instant

data class MarketCoin(
    val coin: Coin,
    val priceUsd: BigDecimal,
    val change24hPercent: BigDecimal,
    val sparkline: List<BigDecimal>,
    val updatedAt: Instant,
)

/** [isLive] is false while prices come only from the local cache. */
data class MarketOverview(
    val coins: List<MarketCoin>,
    val isLive: Boolean,
    val lastUpdated: Instant?,
)

data class PricePoint(
    val timestamp: Instant,
    val priceUsd: BigDecimal,
)
