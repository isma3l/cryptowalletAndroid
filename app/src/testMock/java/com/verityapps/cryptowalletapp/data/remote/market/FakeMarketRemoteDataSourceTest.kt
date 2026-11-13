package com.verityapps.cryptowalletapp.data.remote.market

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeMarketRemoteDataSourceTest {

    // Reads the real fixtures, so a broken JSON file fails here and not on the device.
    private val fixtures = FixtureReader { File("src/mock/assets/fixtures/$it").readText() }
    private val clock = Clock.fixed(Instant.ofEpochMilli(NOW), ZoneOffset.UTC)
    private val dataSource = FakeMarketRemoteDataSource(fixtures, Json { ignoreUnknownKeys = true }, clock)

    @Test
    fun `tickers start at the fixture prices and tick every second`() = runTest {
        dataSource.observeTickers().test {
            val first = awaitItem().associateBy { it.symbol }
            assertEquals("66420.50", first.getValue("BTCUSDT").lastPrice)
            assertEquals("3150.00", first.getValue("ETHUSDT").lastPrice)
            assertEquals("1.00", first.getValue("USDCUSDT").lastPrice)

            awaitItem()
            assertEquals(FakeMarketRemoteDataSource.TICK_INTERVAL_MS, currentTime)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `history is shifted so the newest point is now`() = runTest {
        val history = dataSource.getPriceHistory("BTCUSDT", ChartRange.DAY)

        assertEquals(25, history.size)
        assertEquals(NOW, history.last().timestampMs)
        assertEquals(NOW - 24 * HOUR_MS, history.first().timestampMs)
        assertEquals("66420.50", history.last().price)
    }

    @Test
    fun `every chart range has history ending at the current price`() = runTest {
        ChartRange.entries.forEach { range ->
            listOf("BTCUSDT", "ETHUSDT", "USDCUSDT").forEach { symbol ->
                val history = dataSource.getPriceHistory(symbol, range)
                assertTrue("$symbol $range", history.size >= 2)
                assertEquals("$symbol $range", NOW, history.last().timestampMs)
                assertTrue("$symbol $range", history.zipWithNext().all { (a, b) -> a.timestampMs < b.timestampMs })
            }
        }
    }

    @Test
    fun `unknown symbols have no history`() = runTest {
        assertTrue(dataSource.getPriceHistory("DOGEUSDT", ChartRange.DAY).isEmpty())
    }

    private companion object {
        const val NOW = 1_800_000_000_000L
        const val HOUR_MS = 3_600_000L
    }
}
