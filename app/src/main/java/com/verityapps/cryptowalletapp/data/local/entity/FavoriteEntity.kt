package com.verityapps.cryptowalletapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val coin: String,
    val addedAtMs: Long,
)
