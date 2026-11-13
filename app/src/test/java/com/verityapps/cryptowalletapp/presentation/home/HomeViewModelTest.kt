package com.verityapps.cryptowalletapp.presentation.home

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.usecase.auth.ObserveCurrentUserUseCase
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val overview = MutableStateFlow(MarketOverview(emptyList(), isLive = false, lastUpdated = null))
    private val observeUser: ObserveCurrentUserUseCase = mockk {
        every { this@mockk.invoke() } returns flowOf(User("id", "karlo Demo", "e", AuthProvider.GOOGLE))
    }
    private val observeMarkets: ObserveMarketOverviewUseCase = mockk {
        every { this@mockk.invoke() } returns overview
    }

    private fun viewModel() = HomeViewModel(observeUser, observeMarkets)

    @Test
    fun `user is shown with an uppercase initial`() = runTest {
        viewModel().uiState.test {
            assertEquals(UserUi(initial = "K", displayName = "karlo Demo"), expectMostRecentItem().user)
        }
    }

    @Test
    fun `markets are formatted for display with a trend from the shown value`() = runTest {
        overview.value = MarketOverview(
            coins = listOf(
                marketCoin(Coin.BTC, "66420.50", "2.4", listOf("1", "2")),
                marketCoin(Coin.ETH, "3150.00", "-1.08"),
                marketCoin(Coin.USDC, "1.00", "0.04"),
            ),
            isLive = true,
            lastUpdated = Instant.EPOCH,
        )

        viewModel().uiState.test {
            val markets = expectMostRecentItem().markets

            assertEquals(
                MarketItemUi(Coin.BTC, "Bitcoin", "BTC", "$66,420", "2.4%", Trend.UP, listOf(1f, 2f)),
                markets[0],
            )
            assertEquals("$3,150", markets[1].price)
            assertEquals("1.1%", markets[1].change)
            assertEquals(Trend.DOWN, markets[1].trend)
            assertEquals("$1.00", markets[2].price)
            assertEquals("0.0%", markets[2].change)
            assertEquals(Trend.FLAT, markets[2].trend)
        }
    }

    @Test
    fun `market status reflects loading, live and cached data`() = runTest {
        viewModel().uiState.test {
            assertEquals(MarketStatus.Loading, expectMostRecentItem().marketStatus)

            val coins = listOf(marketCoin(Coin.BTC, "1", "0"))
            overview.value = MarketOverview(coins, isLive = true, lastUpdated = Instant.EPOCH)
            assertEquals(MarketStatus.Live, awaitItem().marketStatus)

            val lastUpdated = Instant.ofEpochSecond(60)
            overview.value = MarketOverview(coins, isLive = false, lastUpdated = lastUpdated)
            assertEquals(MarketStatus.Cached(lastUpdated), awaitItem().marketStatus)
        }
    }

    private fun marketCoin(coin: Coin, price: String, change: String, sparkline: List<String> = emptyList()) =
        MarketCoin(
            coin = coin,
            priceUsd = BigDecimal(price),
            change24hPercent = BigDecimal(change),
            sparkline = sparkline.map(::BigDecimal),
            updatedAt = Instant.EPOCH,
        )
}
