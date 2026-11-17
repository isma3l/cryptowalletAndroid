package com.verityapps.cryptowalletapp.presentation.home

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.ActivityItem
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.AssetPosition
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.PortfolioSummary
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.usecase.auth.ObserveCurrentUserUseCase
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.domain.usecase.portfolio.ObservePortfolioSummaryUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.ObserveActiveWalletUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.StartDemoAccountUseCase
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    private val activeWallet = MutableStateFlow<Wallet?>(null)
    private val observeWallet: ObserveActiveWalletUseCase = mockk {
        every { this@mockk.invoke() } returns activeWallet
    }
    private val startDemo: StartDemoAccountUseCase = mockk()
    private val summary = MutableStateFlow<PortfolioSummary?>(null)
    private val observeSummary: ObservePortfolioSummaryUseCase = mockk {
        every { this@mockk.invoke() } returns summary
    }
    private val clock = Clock.fixed(Instant.parse("2026-11-12T15:00:00Z"), ZoneOffset.UTC)

    private fun viewModel() = HomeViewModel(observeUser, observeMarkets, observeWallet, observeSummary, startDemo, clock)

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

    @Test
    fun `empty state shows until a wallet is active`() = runTest {
        viewModel().uiState.test {
            assertFalse(expectMostRecentItem().hasWallet)

            activeWallet.value = Wallet(1, WalletType.DEMO, null, BigDecimal.TEN, Instant.EPOCH)
            assertTrue(awaitItem().hasWallet)
        }
    }

    @Test
    fun `add wallet opens and closes the sheet`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertFalse(expectMostRecentItem().isAddWalletSheetVisible)

            viewModel.onEvent(HomeUiEvent.AddWalletClicked)
            assertTrue(awaitItem().isAddWalletSheetVisible)

            viewModel.onEvent(HomeUiEvent.AddWalletDismissed)
            assertFalse(awaitItem().isAddWalletSheetVisible)
        }
    }

    @Test
    fun `try demo starts the demo account`() = runTest {
        coEvery { startDemo() } returns Result.success(Wallet(1, WalletType.DEMO, null, BigDecimal.TEN, Instant.EPOCH))
        val viewModel = viewModel()

        viewModel.onEvent(HomeUiEvent.TryDemoClicked)

        coVerify(exactly = 1) { startDemo() }
    }

    @Test
    fun `demo failure shows an error`() = runTest {
        coEvery { startDemo() } returns Result.failure(IOException())
        val viewModel = viewModel()

        viewModel.effects.test {
            viewModel.onEvent(HomeUiEvent.TryDemoClicked)
            assertEquals(HomeUiEffect.ShowError(R.string.demo_error), awaitItem())
        }
    }

    @Test
    fun `portfolio is formatted with balance, change, assets and activity`() = runTest {
        val demo = Wallet(1, WalletType.DEMO, null, BigDecimal("10000"), Instant.EPOCH)
        summary.value = PortfolioSummary(
            wallet = demo,
            totalUsd = BigDecimal("12481.20"),
            change24hUsd = BigDecimal("-312.40"),
            change24hPercent = BigDecimal("-2.44"),
            cashUsd = BigDecimal("8412.30"),
            assets = listOf(
                AssetPosition(Coin.BTC, BigDecimal("0.05"), BigDecimal("3321.03"), BigDecimal("66420.50"), BigDecimal("2.4"), listOf(BigDecimal.ONE)),
            ),
            recentActivity = listOf(
                ActivityItem("a", ActivityType.BUY, Coin.BTC, BigDecimal("0.05"), BigDecimal("3298.10"), Instant.parse("2026-11-12T14:25:00Z")),
                ActivityItem("b", ActivityType.SELL, Coin.ETH, BigDecimal("0.5"), BigDecimal("1576.50"), Instant.parse("2026-11-11T13:00:00Z")),
                ActivityItem("c", ActivityType.RECEIVE, Coin.ETH, BigDecimal("0.5"), null, Instant.parse("2026-10-28T09:14:36Z")),
            ),
            cachedAt = null,
        )

        viewModel().uiState.test {
            val portfolio = expectMostRecentItem().portfolio!!

            assertEquals("$12,481.20", portfolio.totalBalance)
            assertEquals("$312.40 · 2.4%", portfolio.change)
            assertEquals(Trend.DOWN, portfolio.changeTrend)
            assertTrue(portfolio.isSimulated)
            assertTrue(portfolio.canTrade)
            assertEquals(AssetCardUi(Coin.BTC, "Bitcoin", "$3,321.03", "0.05 BTC", "2.4%", Trend.UP, listOf(1f)), portfolio.assets.single())

            val (buy, sell, receive) = portfolio.activity
            assertEquals(ActivityRowUi("a", ActivityType.BUY, "Bitcoin", "0.05 BTC", ActivityDate.Today, "-$3,298.10", isInflow = false), buy)
            assertEquals("+$1,576.50", sell.value)
            assertEquals(ActivityDate.Yesterday, sell.date)
            assertTrue(sell.isInflow)
            assertEquals("+0.5 ETH", receive.value)
            assertEquals(ActivityDate.On(LocalDate.of(2026, 10, 28)), receive.date)
        }
    }

    @Test
    fun `read-only wallets are not simulated and cannot trade`() = runTest {
        val readOnly = Wallet(2, WalletType.READ_ONLY, "0xabc", null, Instant.EPOCH)
        summary.value = PortfolioSummary(readOnly, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, null, emptyList(), emptyList(), null)

        viewModel().uiState.test {
            val portfolio = expectMostRecentItem().portfolio!!
            assertFalse(portfolio.isSimulated)
            assertFalse(portfolio.canTrade)
            assertEquals(Trend.FLAT, portfolio.changeTrend)
        }
    }
}
