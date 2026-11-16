package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val address: String?,
    val startingCashUsd: BigDecimal?,
    val createdAtMs: Long,
    val activatedAtMs: Long,
)
