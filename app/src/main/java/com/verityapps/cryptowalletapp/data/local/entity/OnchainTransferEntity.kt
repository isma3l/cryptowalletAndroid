package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import java.math.BigDecimal

@Entity(
    tableName = "onchain_transfers",
    primaryKeys = ["walletId", "uniqueId"],
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class OnchainTransferEntity(
    val walletId: Long,
    val uniqueId: String,
    val coin: String,
    val direction: String,
    val amount: BigDecimal,
    val timestampMs: Long,
)
