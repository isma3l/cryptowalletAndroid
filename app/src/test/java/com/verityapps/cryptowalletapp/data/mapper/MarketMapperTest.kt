package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import java.math.BigDecimal
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarketMapperTest {

    @Test
    fun `ticker symbols map to coins and back`() {
        assertEquals("BTCUSDT", Coin.BTC.tickerSymbol)
        assertEquals(Coin.USDC, coinForTicker("USDCUSDT"))
        assertNull(coinForTicker("DOGEUSDT"))
    }

    @Test
    fun `ticker maps to a price entity without losing precision`() {
        val entity = TickerDto("ETHUSDT", "3150.123456789", "-1.10", 1_000L).toEntity()

        assertEquals(PriceEntity("ETH", BigDecimal("3150.123456789"), BigDecimal("-1.10"), 1_000L), entity)
    }

    @Test
    fun `unsupported or malformed tickers are dropped`() {
        assertNull(TickerDto("DOGEUSDT", "0.1", "1", 0L).toEntity())
        assertNull(TickerDto("BTCUSDT", "not-a-number", "1", 0L).toEntity())
        assertNull(TickerDto("BTCUSDT", "1", "", 0L).toEntity())
    }

    @Test
    fun `price point maps with its coin, range and fetch time`() {
        val entity = PricePointDto(timestampMs = 10L, price = "66420.50").toEntity(Coin.BTC, ChartRange.DAY, fetchedAtMs = 99L)

        assertEquals("BTC", entity?.coin)
        assertEquals("DAY", entity?.chartRange)
        assertEquals(BigDecimal("66420.50"), entity?.priceUsd)
        assertEquals(99L, entity?.fetchedAtMs)
        assertNull(PricePointDto(10L, "x").toEntity(Coin.BTC, ChartRange.DAY, 0L))
    }

    @Test
    fun `price entity maps to domain with its sparkline`() {
        val sparkline = listOf(BigDecimal.ONE, BigDecimal.TEN)
        val coin = PriceEntity("BTC", BigDecimal("66420.50"), BigDecimal("2.4"), 5_000L).toDomain(sparkline)

        assertEquals(Coin.BTC, coin?.coin)
        assertEquals(sparkline, coin?.sparkline)
        assertEquals(Instant.ofEpochMilli(5_000L), coin?.updatedAt)
        assertNull(PriceEntity("DOGE", BigDecimal.ONE, BigDecimal.ONE, 0L).toDomain(emptyList()))
    }
}
