package com.verityapps.cryptowalletapp.data.remote.market

import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import kotlinx.coroutines.flow.Flow

interface MarketRemoteDataSource {
    /** Live tickers for every supported symbol, at most about one emission per second. */
    fun observeTickers(): Flow<List<TickerDto>>

    suspend fun getPriceHistory(symbol: String, range: ChartRange): List<PricePointDto>
}
