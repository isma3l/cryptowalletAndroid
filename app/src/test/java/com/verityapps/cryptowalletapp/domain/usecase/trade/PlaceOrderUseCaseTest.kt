package com.verityapps.cryptowalletapp.domain.usecase.trade

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderQuote
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.OrderRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceOrderUseCaseTest {

    private val demo = Wallet(1, WalletType.DEMO, null, BigDecimal("10000"), Instant.EPOCH)
    private val activeWallet = MutableStateFlow<Wallet?>(demo)
    private val prices = MutableStateFlow(
        MarketOverview(listOf(MarketCoin(Coin.BTC, BigDecimal("100"), BigDecimal.ZERO, emptyList(), Instant.EPOCH)), true, null),
    )
    private val walletRepository: WalletRepository = mockk { every { observeActiveWallet() } returns activeWallet }
    private val marketRepository: MarketRepository = mockk { every { observeMarketOverview() } returns prices }
    private val portfolioRepository: PortfolioRepository = mockk {
        every { observePortfolio(any()) } answers {
            flowOf(Portfolio(firstArg(), BigDecimal("50"), mapOf(Coin.BTC to BigDecimal("0.3")), emptyMap(), emptyList(), null))
        }
    }
    private val orderRepository: OrderRepository = mockk()
    private val useCase = PlaceOrderUseCase(walletRepository, portfolioRepository, marketRepository, orderRepository)

    @Test
    fun `valid order is stored at the latest price with its fee`() = runTest {
        val order = Order(9, 1, Coin.BTC, OrderSide.BUY, BigDecimal("0.4"), BigDecimal("100"), BigDecimal("0.04"), BigDecimal("40.04"), Instant.EPOCH)
        coEvery { orderRepository.placeOrder(any(), any(), any(), any(), any(), any()) } returns Result.success(order)

        val result = useCase(OrderSide.BUY, Coin.BTC, BigDecimal("0.4"))

        assertEquals(PlaceOrderResult.Placed(order), result)
        coVerify {
            orderRepository.placeOrder(
                walletId = 1,
                coin = Coin.BTC,
                side = OrderSide.BUY,
                amount = BigDecimal("0.4"),
                priceUsd = BigDecimal("100"),
                quote = OrderQuote(BigDecimal("40.00"), BigDecimal("0.04"), BigDecimal("40.04")),
            )
        }
    }

    @Test
    fun `buy beyond the cash is rejected and not stored`() = runTest {
        assertEquals(PlaceOrderResult.Rejected(OrderError.INSUFFICIENT_CASH), useCase(OrderSide.BUY, Coin.BTC, BigDecimal("0.5")))
        coVerify(exactly = 0) { orderRepository.placeOrder(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `sell beyond the holdings is rejected`() = runTest {
        assertEquals(PlaceOrderResult.Rejected(OrderError.INSUFFICIENT_HOLDINGS), useCase(OrderSide.SELL, Coin.BTC, BigDecimal("0.31")))
    }

    @Test
    fun `read-only wallets and missing prices are rejected`() = runTest {
        assertEquals(PlaceOrderResult.Rejected(OrderError.PRICE_UNAVAILABLE), useCase(OrderSide.BUY, Coin.ETH, BigDecimal("0.1")))

        activeWallet.value = demo.copy(type = WalletType.READ_ONLY)
        assertEquals(PlaceOrderResult.Rejected(OrderError.NOT_TRADABLE), useCase(OrderSide.BUY, Coin.BTC, BigDecimal("0.1")))

        activeWallet.value = null
        assertEquals(PlaceOrderResult.Rejected(OrderError.NOT_TRADABLE), useCase(OrderSide.BUY, Coin.BTC, BigDecimal("0.1")))
    }

    @Test
    fun `storage failures are reported`() = runTest {
        coEvery { orderRepository.placeOrder(any(), any(), any(), any(), any(), any()) } returns Result.failure(IOException())

        assertTrue(useCase(OrderSide.SELL, Coin.BTC, BigDecimal("0.1")) is PlaceOrderResult.Failed)
    }
}
