package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderPricing
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.testutil.FakePortfolioDao
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderRepositoryImplTest {

    private val dao = FakePortfolioDao()
    private val clock = Clock.fixed(Instant.ofEpochMilli(5_000L), ZoneOffset.UTC)

    @Test
    fun `placed orders update the demo balances`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val orders = OrderRepositoryImpl(dao, clock, dispatcher)
        val portfolios = PortfolioRepositoryImpl(dao, mockkRemote(), clock, dispatcher)
        val demo = Wallet(1, WalletType.DEMO, null, BigDecimal("10000.00"), Instant.EPOCH)
        val price = BigDecimal("66420.50")
        val amount = BigDecimal("0.00752027")

        portfolios.observePortfolio(demo).test {
            assertEquals(BigDecimal("10000.00"), awaitItem().cashUsd)

            val order = orders.placeOrder(1, Coin.BTC, OrderSide.BUY, amount, price, OrderPricing.quote(OrderSide.BUY, amount, price)).getOrThrow()

            assertEquals(Instant.ofEpochMilli(5_000L), order.executedAt)
            assertEquals(BigDecimal("500.00"), order.totalUsd)
            val updated = awaitItem()
            assertEquals(BigDecimal("9500.00"), updated.cashUsd)
            assertEquals(amount, updated.holdings[Coin.BTC])
            assertEquals("order-${order.id}", updated.activity.first().id)
        }
    }

    private fun mockkRemote() = io.mockk.mockk<com.verityapps.cryptowalletapp.data.remote.wallet.WalletRemoteDataSource>()
}
