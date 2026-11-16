package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("walletId")],
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val walletId: Long,
    val coin: String,
    val side: String,
    val amount: BigDecimal,
    val priceUsd: BigDecimal,
    val feeUsd: BigDecimal,
    val totalUsd: BigDecimal,
    val executedAtMs: Long,
)
