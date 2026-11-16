package com.verityapps.cryptowalletapp.data.remote.demo

import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.domain.model.OrderPricing
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import java.io.File
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeDemoAccountDataSourceTest {

    private val fixtures = FixtureReader { File("src/mock/assets/fixtures/$it").readText() }

    @Test
    fun `replaying the seed orders gives the balances from the design`() = runTest {
        val dataSource = FakeDemoAccountDataSource(fixtures, Json, UnconfinedTestDispatcher(testScheduler))

        val account = dataSource.getDemoAccount()

        var cash = BigDecimal(account.startingCashUsd)
        val holdings = mutableMapOf<String, BigDecimal>()
        account.orders.forEach { order ->
            val side = OrderSide.valueOf(order.side)
            val amount = BigDecimal(order.amount)
            val total = OrderPricing.quote(side, amount, BigDecimal(order.price)).totalUsd
            val sign = if (side == OrderSide.BUY) BigDecimal.ONE else BigDecimal.ONE.negate()
            cash -= total * sign
            holdings.merge(order.coin, amount * sign, BigDecimal::add)
        }

        assertEquals(BigDecimal("10000.00"), BigDecimal(account.startingCashUsd))
        assertEquals(0, BigDecimal("8412.30").compareTo(cash))
        assertEquals(0, BigDecimal("0.05").compareTo(holdings.getValue("BTC")))
        assertEquals(0, BigDecimal("0.2").compareTo(holdings.getValue("ETH")))
        assertEquals(0, BigDecimal("117.87").compareTo(holdings.getValue("USDC")))
    }
}
