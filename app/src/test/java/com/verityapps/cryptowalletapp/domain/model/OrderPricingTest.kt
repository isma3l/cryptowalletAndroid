package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderPricingTest {

    @Test
    fun `buy pays a 0_1 percent fee on top of the gross`() {
        val quote = OrderPricing.quote(OrderSide.BUY, BigDecimal("0.05"), BigDecimal("65896.20"))

        assertEquals(BigDecimal("3294.81"), quote.grossUsd)
        assertEquals(BigDecimal("3.29"), quote.feeUsd)
        assertEquals(BigDecimal("3298.10"), quote.totalUsd)
    }

    @Test
    fun `sell receives the gross minus the fee`() {
        val quote = OrderPricing.quote(OrderSide.SELL, BigDecimal("0.5"), BigDecimal("3156.16"))

        assertEquals(BigDecimal("1578.08"), quote.grossUsd)
        assertEquals(BigDecimal("1.58"), quote.feeUsd)
        assertEquals(BigDecimal("1576.50"), quote.totalUsd)
    }

    @Test
    fun `fee rounds half up to the cent`() {
        // 5.00 * 0.001 = 0.005 -> 0.01
        assertEquals(BigDecimal("0.01"), OrderPricing.quote(OrderSide.BUY, BigDecimal("5"), BigDecimal.ONE).feeUsd)
    }
}
