package com.verityapps.cryptowalletapp.data.remote.market

import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.data.remote.fixture.decode
import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import java.time.Clock
import java.util.Random
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class FakeMarketRemoteDataSource @Inject constructor(
    private val fixtures: FixtureReader,
    private val json: Json,
    private val clock: Clock,
) : MarketRemoteDataSource {

    override fun observeTickers(): Flow<List<TickerDto>> = flow {
        val markets: List<MarketFixture> = fixtures.decode(json, MARKETS_FIXTURE)
        val simulator = RandomWalkPriceSimulator(markets, Random())
        while (true) {
            emit(simulator.next(clock.millis()))
            delay(TICK_INTERVAL_MS)
        }
    }

    /** Fixture timestamps are shifted so the newest point is "now". */
    override suspend fun getPriceHistory(symbol: String, range: ChartRange): List<PricePointDto> {
        val history: Map<String, List<PricePointDto>> = fixtures.decode(json, historyFixture(range))
        val points = history[symbol].orEmpty()
        val newest = points.maxOfOrNull { it.timestampMs } ?: return emptyList()
        val shift = clock.millis() - newest
        return points.map { it.copy(timestampMs = it.timestampMs + shift) }
    }

    private fun historyFixture(range: ChartRange): String = when (range) {
        ChartRange.DAY -> "price_history_1d.json"
        ChartRange.WEEK -> "price_history_1w.json"
        ChartRange.MONTH -> "price_history_1m.json"
        ChartRange.YEAR -> "price_history_1y.json"
        ChartRange.ALL -> "price_history_all.json"
    }

    companion object {
        const val MARKETS_FIXTURE = "markets.json"
        const val TICK_INTERVAL_MS = 1_000L
    }
}
