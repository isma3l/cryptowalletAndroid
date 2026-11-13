package com.verityapps.cryptowalletapp.data.remote.market

import java.math.BigDecimal
import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomWalkPriceSimulatorTest {

    private val markets = listOf(
        MarketFixture("BTCUSDT", "66420.50", "2.4", "0.0002"),
        MarketFixture("USDCUSDT", "1.00", "0.0", "0.0"),
    )

    @Test
    fun `first tick reproduces the fixture price and change`() {
        val tick = RandomWalkPriceSimulator(markets, Random(1)).next(eventTimeMs = 42L)

        assertEquals("66420.50", tick[0].lastPrice)
        assertEquals(BigDecimal("2.40"), BigDecimal(tick[0].priceChangePercent))
        assertEquals("1.00", tick[1].lastPrice)
        assertEquals(42L, tick[0].eventTimeMs)
    }

    @Test
    fun `volatile prices move while stablecoins stay pegged`() {
        val simulator = RandomWalkPriceSimulator(markets, Random(1))
        simulator.next(0L)

        val second = simulator.next(1_000L)

        assertNotEquals("66420.50", second[0].lastPrice)
        assertEquals("1.00", second[1].lastPrice)
        assertEquals("0.00", second[1].priceChangePercent)
    }

    @Test
    fun `same seed produces the same walk`() {
        val a = RandomWalkPriceSimulator(markets, Random(7))
        val b = RandomWalkPriceSimulator(markets, Random(7))

        repeat(20) { assertEquals(a.next(it.toLong()), b.next(it.toLong())) }
    }

    @Test
    fun `prices stay positive and keep cent precision`() {
        val simulator = RandomWalkPriceSimulator(markets, Random(3))

        repeat(5_000) {
            val price = BigDecimal(simulator.next(it.toLong())[0].lastPrice)
            assertTrue(price.signum() > 0)
            assertEquals(2, price.scale())
        }
    }
}
