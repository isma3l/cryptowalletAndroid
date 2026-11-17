package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class PortfolioValuationTest {

    private val wallet = Wallet(1, WalletType.DEMO, null, BigDecimal("10000"), Instant.EPOCH)

    @Test
    fun `total is holdings at market price plus cash`() {
        val summary = PortfolioValuation.summarize(
            portfolio = portfolio(cash = "8412.30", holdings = mapOf(Coin.BTC to "0.05", Coin.ETH to "0.2", Coin.USDC to "117.87")),
            markets = listOf(market(Coin.BTC, "66420.50", "0"), market(Coin.ETH, "3150.00", "0"), market(Coin.USDC, "1.00", "0")),
            recentActivityLimit = 4,
        )

        assertEquals(BigDecimal("12481.20"), summary.totalUsd)
        assertEquals(listOf(Coin.BTC, Coin.ETH, Coin.USDC), summary.assets.map { it.coin })
        assertEquals(BigDecimal("3321.03"), summary.assets[0].valueUsd)
    }

    @Test
    fun `daily change is derived from each coin's 24h price change`() {
        // 1,100 now after +10% was 1,000 a day ago: +100 on a previous total of 1,000 + 500 cash.
        val summary = PortfolioValuation.summarize(
            portfolio = portfolio(cash = "500", holdings = mapOf(Coin.ETH to "1")),
            markets = listOf(market(Coin.ETH, "1100", "10")),
            recentActivityLimit = 4,
        )

        assertEquals(BigDecimal("100.00"), summary.change24hUsd)
        assertEquals(BigDecimal("6.67"), summary.change24hPercent)
    }

    @Test
    fun `losses are negative`() {
        val summary = PortfolioValuation.summarize(
            portfolio = portfolio(cash = null, holdings = mapOf(Coin.ETH to "1")),
            markets = listOf(market(Coin.ETH, "900", "-10")),
            recentActivityLimit = 4,
        )

        assertEquals(BigDecimal("-100.00"), summary.change24hUsd)
        assertEquals(BigDecimal("-10.00"), summary.change24hPercent)
    }

    @Test
    fun `coins without a price yet are left out`() {
        val summary = PortfolioValuation.summarize(
            portfolio = portfolio(cash = "10", holdings = mapOf(Coin.BTC to "1")),
            markets = emptyList(),
            recentActivityLimit = 4,
        )

        assertEquals(BigDecimal("10.00"), summary.totalUsd)
        assertEquals(emptyList<AssetPosition>(), summary.assets)
        assertEquals(BigDecimal("0.00"), summary.change24hPercent)
    }

    @Test
    fun `recent activity is limited`() {
        val activity = (1..6).map { ActivityItem("$it", ActivityType.BUY, Coin.BTC, BigDecimal.ONE, BigDecimal.ONE, Instant.EPOCH) }

        val summary = PortfolioValuation.summarize(portfolio(cash = "0", holdings = emptyMap(), activity = activity), emptyList(), 4)

        assertEquals(listOf("1", "2", "3", "4"), summary.recentActivity.map { it.id })
    }

    private fun portfolio(cash: String?, holdings: Map<Coin, String>, activity: List<ActivityItem> = emptyList()) = Portfolio(
        wallet = wallet,
        cashUsd = cash?.let(::BigDecimal),
        holdings = holdings.mapValues { BigDecimal(it.value) },
        costBasisUsd = emptyMap(),
        activity = activity,
        cachedAt = null,
    )

    private fun market(coin: Coin, price: String, change: String) =
        MarketCoin(coin, BigDecimal(price), BigDecimal(change), emptyList(), Instant.EPOCH)
}
