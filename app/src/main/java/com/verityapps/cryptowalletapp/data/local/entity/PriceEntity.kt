package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "prices")
data class PriceEntity(
    @PrimaryKey val coin: String,
    val priceUsd: BigDecimal,
    val change24hPercent: BigDecimal,
    val updatedAtMs: Long,
)
