package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import java.math.BigDecimal

@Entity(
    tableName = "onchain_balances",
    primaryKeys = ["walletId", "coin"],
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class OnchainBalanceEntity(
    val walletId: Long,
    val coin: String,
    val amount: BigDecimal,
    val updatedAtMs: Long,
)
