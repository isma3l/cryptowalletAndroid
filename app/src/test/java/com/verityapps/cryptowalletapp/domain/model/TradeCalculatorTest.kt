package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeCalculatorTest {

    private val btcPrice = BigDecimal("66420.50")

    @Test
    fun `paying 500 USD buys the amount from the design, fee included`() {
        val amount = TradeCalculator.amountForUsd(OrderSide.BUY, BigDecimal("500"), btcPrice, Coin.BTC)
        val quote = OrderPricing.quote(OrderSide.BUY, amount, btcPrice)

        assertEquals(BigDecimal("0.00752027"), amount)
        assertEquals(BigDecimal("0.50"), quote.feeUsd)
        assertEquals(BigDecimal("500.00"), quote.totalUsd)
    }

    @Test
    fun `receiving a USD amount on a sell accounts for the fee`() {
        val amount = TradeCalculator.amountForUsd(OrderSide.SELL, BigDecimal("999"), BigDecimal("1000"), Coin.ETH)

        assertEquals(BigDecimal("1.00000000"), amount)
        assertEquals(BigDecimal("999.00"), OrderPricing.quote(OrderSide.SELL, amount, BigDecimal("1000")).totalUsd)
    }

    @Test
    fun `amounts are rounded down to the coin's trading decimals`() {
        assertEquals(6, TradeCalculator.amountForUsd(OrderSide.BUY, BigDecimal("10"), BigDecimal("1.00"), Coin.USDC).scale())
        assertEquals(8, Coin.ETH.tradeDecimals)
    }

    @Test
    fun `zero or negative input gives zero`() {
        assertEquals(BigDecimal.ZERO, TradeCalculator.amountForUsd(OrderSide.BUY, BigDecimal.ZERO, btcPrice, Coin.BTC))
        assertEquals(BigDecimal.ZERO, TradeCalculator.amountForUsd(OrderSide.BUY, BigDecimal.TEN, BigDecimal.ZERO, Coin.BTC))
    }

    @Test
    fun `max buy never costs more than the cash`() {
        listOf("8412.30", "0.99", "1234.56", "10000").forEach { cash ->
            val amount = TradeCalculator.maxBuyAmount(BigDecimal(cash), btcPrice, Coin.BTC)
            val total = OrderPricing.quote(OrderSide.BUY, amount, btcPrice).totalUsd
            assertTrue("cash $cash, total $total", total <= BigDecimal(cash))
            assertTrue("cash $cash leaves less than one cent per step", BigDecimal(cash) - total < BigDecimal("0.02"))
        }
    }

    @Test
    fun `fractions use cash for buys and holdings for sells`() {
        val half = TradeCalculator.amountForFraction(
            OrderSide.SELL, BigDecimal("0.5"), cashUsd = BigDecimal.ZERO, holding = BigDecimal("0.05"), priceUsd = btcPrice, coin = Coin.BTC,
        )
        val all = TradeCalculator.amountForFraction(
            OrderSide.SELL, BigDecimal.ONE, cashUsd = BigDecimal.ZERO, holding = BigDecimal("0.123456789"), priceUsd = btcPrice, coin = Coin.BTC,
        )
        val quarterBuy = TradeCalculator.amountForFraction(
            OrderSide.BUY, BigDecimal("0.25"), cashUsd = BigDecimal("8412.30"), holding = BigDecimal.ZERO, priceUsd = btcPrice, coin = Coin.BTC,
        )

        assertEquals(BigDecimal("0.02500000"), half)
        assertEquals(BigDecimal("0.123456789"), all)
        assertTrue(OrderPricing.quote(OrderSide.BUY, quarterBuy, btcPrice).totalUsd <= BigDecimal("2103.075"))
    }
}
