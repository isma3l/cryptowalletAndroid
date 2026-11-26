package com.verityapps.cryptowalletapp.presentation.trade

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AssetPosition
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.PortfolioSummary
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.domain.usecase.portfolio.ObservePortfolioSummaryUseCase
import com.verityapps.cryptowalletapp.domain.usecase.trade.PlaceOrderResult
import com.verityapps.cryptowalletapp.domain.usecase.trade.PlaceOrderUseCase
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TradeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val demo = Wallet(1, WalletType.DEMO, null, BigDecimal("10000"), Instant.EPOCH)
    private val summary = MutableStateFlow<PortfolioSummary?>(summary(demo))
    private val overview = MutableStateFlow(
        MarketOverview(
            coins = listOf(
                MarketCoin(Coin.BTC, BigDecimal("66420.50"), BigDecimal.ZERO, emptyList(), Instant.EPOCH),
                MarketCoin(Coin.ETH, BigDecimal("3150.00"), BigDecimal.ZERO, emptyList(), Instant.EPOCH),
            ),
            isLive = true,
            lastUpdated = null,
        ),
    )
    private val observeSummary: ObservePortfolioSummaryUseCase = mockk { every { this@mockk.invoke() } returns summary }
    private val observeOverview: ObserveMarketOverviewUseCase = mockk { every { this@mockk.invoke() } returns overview }
    private val placeOrder: PlaceOrderUseCase = mockk()

    private fun viewModel(side: String = "BUY", coin: String? = null) = TradeViewModel(
        SavedStateHandle(mapOf("side" to side, "coin" to coin)),
        observeSummary,
        observeOverview,
        placeOrder,
    )

    private fun TradeViewModel.type(text: String) = text.forEach { char ->
        onEvent(TradeUiEvent.KeyPressed(if (char == '.') KeypadKey.DecimalPoint else KeypadKey.Digit(char.digitToInt())))
    }

    @Test
    fun `starts empty on the requested side and coin`() = runTest {
        viewModel(side = "SELL", coin = "ETH").uiState.test {
            val state = expectMostRecentItem()
            assertEquals(OrderSide.SELL, state.side)
            assertEquals(Coin.ETH, state.coin)
            assertEquals("$0", state.amount)
            assertEquals("0.200000 ETH", state.available)
            assertNull(state.error)
            assertFalse(state.canConfirm)
        }
    }

    @Test
    fun `typing 500 dollars shows the design numbers`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            val state = expectMostRecentItem()

            assertEquals("$500", state.amount)
            assertEquals("0.007520 BTC", state.equivalent)
            assertEquals("$8,412.30", state.available)
            assertEquals("$66,420.50", state.price)
            assertEquals("$0.50", state.fee)
            assertEquals("0.007520 BTC", state.orderAmount)
            assertTrue(state.canConfirm)
        }
    }

    @Test
    fun `spending more than the cash shows an error and disables confirm`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("9000")
            val state = expectMostRecentItem()

            assertEquals(OrderError.INSUFFICIENT_CASH, state.error)
            assertFalse(state.canConfirm)
        }
    }

    @Test
    fun `max sells exactly what is held`() = runTest {
        val viewModel = viewModel(side = "SELL")
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.onEvent(TradeUiEvent.FractionSelected(100))
            val state = expectMostRecentItem()

            assertEquals("0.050000 BTC", state.orderAmount)
            assertTrue(state.canConfirm)
        }
    }

    @Test
    fun `switching unit keeps the order and lets the user type crypto`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            expectMostRecentItem()

            viewModel.onEvent(TradeUiEvent.UnitToggled)
            val crypto = expectMostRecentItem()
            assertEquals(InputUnit.COIN, crypto.inputUnit)
            assertEquals("0.00752027 BTC", crypto.amount)
            assertEquals("$500.00", crypto.equivalent)

            viewModel.onEvent(TradeUiEvent.KeyPressed(KeypadKey.Backspace))
            assertEquals("0.0075202 BTC", expectMostRecentItem().amount)
        }
    }

    @Test
    fun `changing side clears the amount`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            expectMostRecentItem()

            viewModel.onEvent(TradeUiEvent.SideSelected(OrderSide.SELL))
            val state = expectMostRecentItem()
            assertEquals("$0", state.amount)
            assertEquals(OrderSide.SELL, state.side)
        }
    }

    @Test
    fun `confirming places the order and closes the screen`() = runTest {
        val order = Order(1, 1, Coin.BTC, OrderSide.BUY, BigDecimal("0.00752027"), BigDecimal("66420.50"), BigDecimal("0.50"), BigDecimal("500.00"), Instant.EPOCH)
        coEvery { placeOrder(OrderSide.BUY, Coin.BTC, BigDecimal("0.00752027")) } returns PlaceOrderResult.Placed(order)
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            expectMostRecentItem()

            viewModel.effects.test {
                viewModel.onEvent(TradeUiEvent.ConfirmClicked)
                assertEquals(TradeUiEffect.OrderPlaced, awaitItem())
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a rejection from the use case is shown as an error`() = runTest {
        coEvery { placeOrder(any(), any(), any()) } returns PlaceOrderResult.Rejected(OrderError.INSUFFICIENT_CASH)
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            expectMostRecentItem()

            viewModel.onEvent(TradeUiEvent.ConfirmClicked)

            val state = expectMostRecentItem()
            assertEquals(OrderError.INSUFFICIENT_CASH, state.error)
            assertFalse(state.isSubmitting)
        }
    }

    @Test
    fun `storage failures show a message`() = runTest {
        coEvery { placeOrder(any(), any(), any()) } returns PlaceOrderResult.Failed(IOException())
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("500")
            expectMostRecentItem()

            viewModel.effects.test {
                viewModel.onEvent(TradeUiEvent.ConfirmClicked)
                assertEquals(TradeUiEffect.ShowFailure, awaitItem())
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `read-only wallets cannot trade`() = runTest {
        summary.value = summary(demo.copy(type = WalletType.READ_ONLY))
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.type("10")
            val state = expectMostRecentItem()

            assertFalse(state.isTradable)
            assertEquals(OrderError.NOT_TRADABLE, state.error)
            assertFalse(state.canConfirm)
        }
        coVerify(exactly = 0) { placeOrder(any(), any(), any()) }
    }

    private fun summary(wallet: Wallet) = PortfolioSummary(
        wallet = wallet,
        totalUsd = BigDecimal("12481.20"),
        change24hUsd = BigDecimal.ZERO,
        change24hPercent = BigDecimal.ZERO,
        cashUsd = BigDecimal("8412.30"),
        assets = listOf(
            AssetPosition(Coin.BTC, BigDecimal("0.05"), BigDecimal("3321.03"), BigDecimal("66420.50"), BigDecimal.ZERO, emptyList()),
            AssetPosition(Coin.ETH, BigDecimal("0.2"), BigDecimal("630.00"), BigDecimal("3150.00"), BigDecimal.ZERO, emptyList()),
        ),
        recentActivity = emptyList(),
        cachedAt = null,
    )
}
