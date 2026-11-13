package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import com.verityapps.cryptowalletapp.data.remote.market.MarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.testutil.FakeMarketDao
import com.verityapps.cryptowalletapp.testutil.awaitItemMatching
import java.io.IOException
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MarketRepositoryImplTest {

    private val dao = FakeMarketDao()
    private val clock = Clock.fixed(Instant.ofEpochMilli(NOW), ZoneOffset.UTC)

    private fun TestScope.repository(remote: MarketRemoteDataSource) =
        MarketRepositoryImpl(remote, dao, clock, UnconfinedTestDispatcher(testScheduler), backgroundScope)

    @Test
    fun `live tickers are written to the cache and emitted as live`() = runTest {
        val remote = FakeRemote(tickers = flow { emit(listOf(btcTicker)); awaitCancellation() })

        repository(remote).observeMarketOverview().test {
            val overview = awaitItemMatching { it.isLive }

            assertEquals(listOf(Coin.BTC), overview.coins.map { it.coin })
            assertEquals(BigDecimal("66420.50"), overview.coins.single().priceUsd)
            assertEquals(Instant.ofEpochMilli(NOW), overview.lastUpdated)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(BigDecimal("66420.50"), dao.prices.value.getValue("BTC").priceUsd)
    }

    @Test
    fun `cached prices are served with last updated time when the stream fails`() = runTest {
        dao.upsertPrices(listOf(PriceEntity("ETH", BigDecimal("3150.00"), BigDecimal("-1.1"), 1_234L)))
        val remote = FakeRemote(tickers = flow { throw IOException("offline") })

        repository(remote).observeMarketOverview().test {
            val overview = awaitItemMatching { it.coins.isNotEmpty() }

            assertFalse(overview.isLive)
            assertEquals(Coin.ETH, overview.coins.single().coin)
            assertEquals(Instant.ofEpochMilli(1_234L), overview.lastUpdated)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `stream is retried after a failure`() = runTest {
        var attempts = 0
        val remote = FakeRemote(
            tickers = flow {
                attempts++
                if (attempts == 1) throw IOException("dropped")
                emit(listOf(btcTicker))
                awaitCancellation()
            },
        )

        repository(remote).observeMarketOverview().test {
            awaitItemMatching { it.isLive }
            assertEquals(2, attempts)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `history is fetched once and reused while fresh`() = runTest {
        val remote = FakeRemote(
            tickers = flow { emit(listOf(btcTicker)); awaitCancellation() },
            history = listOf(PricePointDto(1L, "65000"), PricePointDto(2L, "66000")),
        )
        val repository = repository(remote)

        repository.observeMarketOverview().test {
            val overview = awaitItemMatching { it.isLive && it.coins.single().sparkline.isNotEmpty() }
            assertEquals(listOf(BigDecimal("65000"), BigDecimal("66000")), overview.coins.single().sparkline)
            cancelAndIgnoreRemainingEvents()
        }
        repository.observeMarketOverview().test {
            awaitItemMatching { it.isLive }
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(Coin.entries.size, remote.historyCalls)
    }

    @Test
    fun `stale history is refetched`() = runTest {
        val stale = NOW - MarketRepositoryImpl.HISTORY_TTL_MS - 1
        dao.points.value = Coin.entries.map {
            PricePointEntity(it.name, ChartRange.DAY.name, 1L, BigDecimal.ONE, stale)
        }
        val remote = FakeRemote(
            tickers = flow { awaitCancellation() },
            history = listOf(PricePointDto(5L, "2")),
        )

        repository(remote).observeMarketOverview().test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(Coin.entries.size, remote.historyCalls)
        assertTrue(dao.points.value.all { it.fetchedAtMs == NOW && it.priceUsd == BigDecimal("2") })
    }

    @Test
    fun `history failure does not stop live prices`() = runTest {
        val remote = FakeRemote(
            tickers = flow { emit(listOf(btcTicker)); awaitCancellation() },
            historyError = IOException("no history"),
        )

        repository(remote).observeMarketOverview().test {
            val overview = awaitItemMatching { it.isLive }
            assertTrue(overview.coins.single().sparkline.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `price history for a coin and range is fetched and emitted oldest first`() = runTest {
        val remote = FakeRemote(
            tickers = flow { awaitCancellation() },
            history = listOf(PricePointDto(2L, "66000"), PricePointDto(1L, "65000")),
        )

        repository(remote).observePriceHistory(Coin.BTC, ChartRange.WEEK).test {
            val points = awaitItemMatching { it.isNotEmpty() }
            assertEquals(listOf(1L, 2L), points.map { it.timestamp.toEpochMilli() })
            assertEquals(BigDecimal("65000"), points.first().priceUsd)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(listOf("WEEK"), dao.points.value.map { it.chartRange }.distinct())
    }

    @Test
    fun `cached history is shown when the refresh fails`() = runTest {
        dao.points.value = listOf(PricePointEntity("ETH", ChartRange.MONTH.name, 7L, BigDecimal("3000"), fetchedAtMs = 0L))
        val remote = FakeRemote(tickers = flow { awaitCancellation() }, historyError = IOException("offline"))

        repository(remote).observePriceHistory(Coin.ETH, ChartRange.MONTH).test {
            assertEquals(listOf(BigDecimal("3000")), awaitItem().map { it.priceUsd })
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(1, remote.historyCalls)
    }

    private class FakeRemote(
        private val tickers: Flow<List<TickerDto>>,
        private val history: List<PricePointDto> = emptyList(),
        private val historyError: Exception? = null,
    ) : MarketRemoteDataSource {
        var historyCalls = 0

        override fun observeTickers(): Flow<List<TickerDto>> = tickers

        override suspend fun getPriceHistory(symbol: String, range: ChartRange): List<PricePointDto> {
            historyCalls++
            historyError?.let { throw it }
            return history
        }
    }

    private companion object {
        const val NOW = 1_767_225_600_000L
        val btcTicker = TickerDto("BTCUSDT", "66420.50", "2.4", NOW)
    }
}
