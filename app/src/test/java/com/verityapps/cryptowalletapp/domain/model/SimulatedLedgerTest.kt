package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SimulatedLedgerTest {

    @Test
    fun `buys spend cash and add holdings, sells do the opposite`() {
        val balances = SimulatedLedger.balances(
            startingCashUsd = BigDecimal("10000.00"),
            orders = listOf(
                order(Coin.ETH, OrderSide.BUY, "0.7", total = "1927.52"),
                order(Coin.ETH, OrderSide.SELL, "0.5", total = "1576.50"),
                order(Coin.BTC, OrderSide.BUY, "0.05", total = "3298.10"),
            ),
        )

        assertEquals(BigDecimal("6350.88"), balances.cashUsd)
        assertEquals(BigDecimal("0.2"), balances.holdings[Coin.ETH])
        assertEquals(BigDecimal("0.05"), balances.holdings[Coin.BTC])
    }

    @Test
    fun `fully sold coins are not listed`() {
        val balances = SimulatedLedger.balances(
            startingCashUsd = BigDecimal("100"),
            orders = listOf(
                order(Coin.USDC, OrderSide.BUY, "10", total = "10.01"),
                order(Coin.USDC, OrderSide.SELL, "10.0", total = "9.99"),
            ),
        )

        assertFalse(Coin.USDC in balances.holdings)
        assertEquals(BigDecimal("99.98"), balances.cashUsd)
    }

    @Test
    fun `cost basis follows the average cost method`() {
        val balances = SimulatedLedger.balances(
            startingCashUsd = BigDecimal("10000"),
            orders = listOf(
                order(Coin.ETH, OrderSide.BUY, "0.7", total = "1927.52", at = 1),
                order(Coin.ETH, OrderSide.SELL, "0.5", total = "1576.50", at = 2),
            ),
        )

        // 1927.52 * 0.2 / 0.7: selling keeps the average price of what's left.
        assertEquals(0, BigDecimal("550.72").compareTo(balances.costBasisUsd.getValue(Coin.ETH)))
    }

    @Test
    fun `selling everything resets the cost basis for later buys`() {
        val balances = SimulatedLedger.balances(
            startingCashUsd = BigDecimal("10000"),
            orders = listOf(
                order(Coin.BTC, OrderSide.BUY, "0.05", total = "3298.10", at = 3),
                order(Coin.BTC, OrderSide.BUY, "0.1", total = "4204.20", at = 1),
                order(Coin.BTC, OrderSide.SELL, "0.1", total = "6383.61", at = 2),
            ),
        )

        assertEquals(BigDecimal("3298.10"), balances.costBasisUsd[Coin.BTC])
        assertEquals(BigDecimal("0.05"), balances.holdings[Coin.BTC])
    }

    private fun order(coin: Coin, side: OrderSide, amount: String, total: String, at: Long = 0) = Order(
        id = 0,
        walletId = 1,
        coin = coin,
        side = side,
        amount = BigDecimal(amount),
        priceUsd = BigDecimal.ONE,
        feeUsd = BigDecimal.ZERO,
        totalUsd = BigDecimal(total),
        executedAt = Instant.ofEpochSecond(at),
    )
}
