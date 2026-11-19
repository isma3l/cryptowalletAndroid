package com.verityapps.cryptowalletapp.domain.usecase.coin

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.CoinPosition
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.PricePoint
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.FavoritesRepository
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.runs
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveCoinDetailUseCaseTest {

    private val market = MutableStateFlow(overview(price = "66420.50", updatedAt = 100L))
    private val activeWallet = MutableStateFlow<Wallet?>(null)
    private val portfolios = mutableMapOf<Long, Portfolio>()
    private val marketRepository: MarketRepository = mockk {
        every { observeMarketOverview() } returns market
        every { observePriceHistory(Coin.BTC, ChartRange.WEEK) } returns flowOf(
            listOf(PricePoint(Instant.ofEpochMilli(10L), BigDecimal("64850.00")), PricePoint(Instant.ofEpochMilli(50L), BigDecimal("65980.00"))),
        )
    }
    private val walletRepository: WalletRepository = mockk { every { observeActiveWallet() } returns activeWallet }
    private val portfolioRepository: PortfolioRepository = mockk {
        every { observePortfolio(any()) } answers { flowOf(portfolios.getValue(firstArg<Wallet>().id)) }
    }
    private val favoritesRepository: FavoritesRepository = mockk {
        every { observeIsFavorite(Coin.BTC) } returns flowOf(true)
    }
    private val useCase = ObserveCoinDetailUseCase(marketRepository, walletRepository, portfolioRepository, favoritesRepository)

    @Test
    fun `chart ends with the live price and the change is measured over the range`() = runTest {
        useCase(Coin.BTC, ChartRange.WEEK).test {
            val detail = awaitItem()

            assertEquals(BigDecimal("66420.50"), detail.priceUsd)
            assertEquals(listOf("64850.00", "65980.00", "66420.50"), detail.history.map { it.priceUsd.toPlainString() })
            assertEquals(BigDecimal("1570.50"), detail.rangeChangeUsd)
            assertEquals(BigDecimal("2.42"), detail.rangeChangePercent)
            assertTrue(detail.isFavorite)
            assertNull(detail.position)
            assertFalse(detail.canTrade)
        }
    }

    @Test
    fun `demo position shows average buy price and profit`() = runTest {
        val demo = Wallet(1, WalletType.DEMO, null, BigDecimal("10000"), Instant.EPOCH)
        portfolios[1] = portfolio(demo, holdings = "0.05", costBasis = BigDecimal("3298.10"))
        activeWallet.value = demo

        useCase(Coin.BTC, ChartRange.WEEK).test {
            val detail = awaitItem()

            assertEquals(
                CoinPosition(BigDecimal("0.05"), BigDecimal("3321.03"), BigDecimal("65962.00"), BigDecimal("22.93")),
                detail.position,
            )
            assertTrue(detail.canTrade)
        }
    }

    @Test
    fun `read-only position has no purchase data and cannot trade`() = runTest {
        val readOnly = Wallet(2, WalletType.READ_ONLY, "0xabc", null, Instant.EPOCH)
        portfolios[2] = portfolio(readOnly, holdings = "0.05", costBasis = null)
        activeWallet.value = readOnly

        useCase(Coin.BTC, ChartRange.WEEK).test {
            val detail = awaitItem()
            assertNull(detail.position?.averageBuyPriceUsd)
            assertNull(detail.position?.profitLossUsd)
            assertFalse(detail.canTrade)
        }
    }

    @Test
    fun `nothing is valued before the first price arrives`() = runTest {
        market.value = MarketOverview(emptyList(), isLive = false, lastUpdated = null)

        useCase(Coin.BTC, ChartRange.WEEK).test {
            val detail = awaitItem()
            assertNull(detail.priceUsd)
            assertNull(detail.rangeChangeUsd)
            assertEquals(2, detail.history.size)
        }
    }

    @Test
    fun `set favorite delegates to the repository`() = runTest {
        val repository: FavoritesRepository = mockk { coEvery { setFavorite(any(), any()) } just runs }

        SetFavoriteUseCase(repository)(Coin.ETH, favorite = true)

        coVerify { repository.setFavorite(Coin.ETH, true) }
    }

    private fun portfolio(wallet: Wallet, holdings: String, costBasis: BigDecimal?) = Portfolio(
        wallet = wallet,
        cashUsd = null,
        holdings = mapOf(Coin.BTC to BigDecimal(holdings)),
        costBasisUsd = costBasis?.let { mapOf(Coin.BTC to it) } ?: emptyMap(),
        activity = emptyList(),
        cachedAt = null,
    )

    private fun overview(price: String, updatedAt: Long) = MarketOverview(
        coins = listOf(MarketCoin(Coin.BTC, BigDecimal(price), BigDecimal("2.4"), emptyList(), Instant.ofEpochMilli(updatedAt))),
        isLive = true,
        lastUpdated = null,
    )
}
