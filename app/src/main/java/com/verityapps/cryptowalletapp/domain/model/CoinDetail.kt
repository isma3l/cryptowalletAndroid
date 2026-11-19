package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal

data class CoinDetail(
    val coin: Coin,
    /** Null until the first live price arrives. */
    val priceUsd: BigDecimal?,
    /** Oldest first, ending with the live price. */
    val history: List<PricePoint>,
    val rangeChangeUsd: BigDecimal?,
    val rangeChangePercent: BigDecimal?,
    val isFavorite: Boolean,
    val position: CoinPosition?,
    val canTrade: Boolean,
)

data class CoinPosition(
    val amount: BigDecimal,
    val valueUsd: BigDecimal,
    /** Null for read-only wallets, whose purchase prices are unknown. */
    val averageBuyPriceUsd: BigDecimal?,
    val profitLossUsd: BigDecimal?,
)
