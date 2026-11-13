package com.verityapps.cryptowalletapp.data.remote.market.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Shaped like a Binance 24h ticker stream event (`<symbol>@ticker`). */
@Serializable
data class TickerDto(
    @SerialName("s") val symbol: String,
    @SerialName("c") val lastPrice: String,
    @SerialName("P") val priceChangePercent: String,
    @SerialName("E") val eventTimeMs: Long,
)
