package com.verityapps.cryptowalletapp.data.remote.market.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PricePointDto(
    @SerialName("t") val timestampMs: Long,
    @SerialName("p") val price: String,
)
