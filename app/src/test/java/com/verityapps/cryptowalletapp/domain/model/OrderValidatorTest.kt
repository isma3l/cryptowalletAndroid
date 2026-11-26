package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OrderValidatorTest {

    private val price = BigDecimal("100")

    private fun validate(side: OrderSide, amount: String, cash: String = "1000", holding: String = "1") =
        OrderValidator.validate(
            side = side,
            amount = BigDecimal(amount),
            quote = OrderPricing.quote(side, BigDecimal(amount), price),
            cashUsd = BigDecimal(cash),
            holding = BigDecimal(holding),
        )

    @Test
    fun `valid buy and sell pass`() {
        assertNull(validate(OrderSide.BUY, "1"))
        assertNull(validate(OrderSide.SELL, "1"))
    }

    @Test
    fun `cannot spend more than the available cash, fee included`() {
        // 10 * 100 = 1000 + 1.00 fee > 1000 cash.
        assertEquals(OrderError.INSUFFICIENT_CASH, validate(OrderSide.BUY, "10", cash = "1000"))
        assertNull(validate(OrderSide.BUY, "10", cash = "1001"))
    }

    @Test
    fun `cannot sell more than is held`() {
        assertEquals(OrderError.INSUFFICIENT_HOLDINGS, validate(OrderSide.SELL, "1.00000001", holding = "1"))
    }

    @Test
    fun `empty and tiny orders are rejected`() {
        assertEquals(OrderError.EMPTY, validate(OrderSide.BUY, "0"))
        assertEquals(OrderError.BELOW_MINIMUM, validate(OrderSide.BUY, "0.005"))
    }
}
