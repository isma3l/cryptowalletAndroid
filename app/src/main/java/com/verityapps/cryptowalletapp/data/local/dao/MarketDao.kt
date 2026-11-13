package com.verityapps.cryptowalletapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MarketDao {

    @Query("SELECT * FROM prices")
    abstract fun observePrices(): Flow<List<PriceEntity>>

    @Upsert
    abstract suspend fun upsertPrices(prices: List<PriceEntity>)

    @Query("SELECT * FROM price_points WHERE chartRange = :chartRange ORDER BY timestampMs")
    abstract fun observePricePoints(chartRange: String): Flow<List<PricePointEntity>>

    @Query("SELECT * FROM price_points WHERE coin = :coin AND chartRange = :chartRange ORDER BY timestampMs")
    abstract fun observePricePoints(coin: String, chartRange: String): Flow<List<PricePointEntity>>

    @Query("SELECT MAX(fetchedAtMs) FROM price_points WHERE coin = :coin AND chartRange = :chartRange")
    abstract suspend fun lastHistoryFetchMs(coin: String, chartRange: String): Long?

    @Query("DELETE FROM price_points WHERE coin = :coin AND chartRange = :chartRange")
    protected abstract suspend fun deletePricePoints(coin: String, chartRange: String)

    @Insert
    protected abstract suspend fun insertPricePoints(points: List<PricePointEntity>)

    @Transaction
    open suspend fun replacePricePoints(coin: String, chartRange: String, points: List<PricePointEntity>) {
        deletePricePoints(coin, chartRange)
        insertPricePoints(points)
    }
}
