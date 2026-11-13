package com.verityapps.cryptowalletapp.core.common.format

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `formatUsd uses grouping and two decimals`() {
        assertEquals("$12,481.20", formatUsd(BigDecimal("12481.2")))
        assertEquals("$1.00", formatUsd(BigDecimal.ONE))
    }

    @Test
    fun `formatUsd rounds half even to cents`() {
        assertEquals("$0.12", formatUsd(BigDecimal("0.125")))
        assertEquals("$0.14", formatUsd(BigDecimal("0.135")))
    }

    @Test
    fun `formatSignedUsd adds plus for gains and minus for losses`() {
        assertEquals("+$1,576.50", formatSignedUsd(BigDecimal("1576.5")))
        assertEquals("-$3,298.10", formatSignedUsd(BigDecimal("-3298.1")))
        assertEquals("$0.00", formatSignedUsd(BigDecimal.ZERO))
    }

    @Test
    fun `formatCryptoAmount drops trailing zeros and appends the symbol`() {
        assertEquals("0.05 BTC", formatCryptoAmount(BigDecimal("0.05000000"), "BTC"))
        assertEquals("117.87 USDC", formatCryptoAmount(BigDecimal("117.870000"), "USDC"))
        assertEquals("1,250 ETH", formatCryptoAmount(BigDecimal("1250"), "ETH"))
    }

    @Test
    fun `formatCryptoAmount truncates instead of rounding up`() {
        assertEquals("0.00752 BTC", formatCryptoAmount(BigDecimal("0.0075209"), "BTC", maxFractionDigits = 5))
    }

    @Test
    fun `formatPercent shows magnitude with one decimal`() {
        assertEquals("2.6%", formatPercent(BigDecimal("2.6")))
        assertEquals("1.1%", formatPercent(BigDecimal("-1.08")))
    }

    @Test
    fun `formatPrice drops cents from large prices only`() {
        assertEquals("$66,420", formatPrice(BigDecimal("66420.50")))
        assertEquals("$3,150", formatPrice(BigDecimal("3150.00")))
        assertEquals("$999.99", formatPrice(BigDecimal("999.99")))
        assertEquals("$1.00", formatPrice(BigDecimal.ONE))
    }

    @Test
    fun `formatCryptoFixed keeps trailing zeros and truncates`() {
        assertEquals("0.007520 BTC", formatCryptoFixed(BigDecimal("0.00752027"), "BTC", 6))
        assertEquals("117.87 USDC", formatCryptoFixed(BigDecimal("117.879"), "USDC", 2))
    }
}
