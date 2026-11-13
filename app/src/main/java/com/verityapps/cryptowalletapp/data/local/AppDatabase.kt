package com.verityapps.cryptowalletapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.verityapps.cryptowalletapp.data.local.dao.MarketDao
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity

@Database(
    entities = [
        PriceEntity::class,
        PricePointEntity::class,
    ],
    version = 1,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketDao(): MarketDao
}
