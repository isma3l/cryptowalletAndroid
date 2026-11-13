package com.verityapps.cryptowalletapp.testutil

import com.verityapps.cryptowalletapp.data.local.dao.MarketDao
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory stand-in for the Room DAO so repository tests run on the JVM. */
class FakeMarketDao : MarketDao() {
    val prices = MutableStateFlow<Map<String, PriceEntity>>(emptyMap())
    val points = MutableStateFlow<List<PricePointEntity>>(emptyList())

    override fun observePrices(): Flow<List<PriceEntity>> = prices.map { it.values.toList() }

    override suspend fun upsertPrices(prices: List<PriceEntity>) {
        this.prices.update { current -> current + prices.associateBy { it.coin } }
    }

    override fun observePricePoints(chartRange: String): Flow<List<PricePointEntity>> =
        points.map { all -> all.filter { it.chartRange == chartRange }.sortedBy { it.timestampMs } }

    override fun observePricePoints(coin: String, chartRange: String): Flow<List<PricePointEntity>> =
        points.map { all -> all.filter { it.coin == coin && it.chartRange == chartRange }.sortedBy { it.timestampMs } }

    override suspend fun lastHistoryFetchMs(coin: String, chartRange: String): Long? =
        points.value.filter { it.coin == coin && it.chartRange == chartRange }.maxOfOrNull { it.fetchedAtMs }

    override suspend fun deletePricePoints(coin: String, chartRange: String) {
        points.update { all -> all.filterNot { it.coin == coin && it.chartRange == chartRange } }
    }

    override suspend fun insertPricePoints(points: List<PricePointEntity>) {
        this.points.update { it + points }
    }
}
