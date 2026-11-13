package com.verityapps.cryptowalletapp.data.remote.market

import kotlinx.serialization.Serializable

@Serializable
data class MarketFixture(
    val symbol: String,
    val basePrice: String,
    val priceChangePercent24h: String,
    val volatility: String,
)
