package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import java.math.BigDecimal

@Entity(
    tableName = "price_points",
    primaryKeys = ["coin", "chartRange", "timestampMs"],
)
data class PricePointEntity(
    val coin: String,
    val chartRange: String,
    val timestampMs: Long,
    val priceUsd: BigDecimal,
    val fetchedAtMs: Long,
)
