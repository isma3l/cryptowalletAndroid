package com.verityapps.cryptowalletapp.data.remote.market

import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class BinanceMarketRemoteDataSource @Inject constructor() : MarketRemoteDataSource {

    override fun observeTickers(): Flow<List<TickerDto>> = TODO("not implemented yet")

    override suspend fun getPriceHistory(symbol: String, range: ChartRange): List<PricePointDto> =
        TODO("not implemented yet")
}
