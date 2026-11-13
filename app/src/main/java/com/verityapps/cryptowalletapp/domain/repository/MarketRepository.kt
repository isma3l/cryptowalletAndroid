package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.PricePoint
import kotlinx.coroutines.flow.Flow

interface MarketRepository {
    /** Emits cached prices and keeps them refreshed from the live stream while collected. */
    fun observeMarketOverview(): Flow<MarketOverview>

    /** Cached history for the chart, oldest first; refreshed from the network when stale. */
    fun observePriceHistory(coin: Coin, range: ChartRange): Flow<List<PricePoint>>
}
