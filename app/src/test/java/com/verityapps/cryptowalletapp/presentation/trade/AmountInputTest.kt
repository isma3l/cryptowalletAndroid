package com.verityapps.cryptowalletapp.presentation.trade

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInputTest {

    private fun type(vararg keys: KeypadKey, maxDecimals: Int = 2): String =
        keys.fold("") { text, key -> applyKey(text, key, maxDecimals) }

    private val dot = KeypadKey.DecimalPoint
    private fun d(n: Int) = KeypadKey.Digit(n)

    @Test
    fun `digits append and backspace removes the last one`() {
        assertEquals("500", type(d(5), d(0), d(0)))
        assertEquals("50", type(d(5), d(0), d(0), KeypadKey.Backspace))
        assertEquals("", applyKey("", KeypadKey.Backspace, 2))
    }

    @Test
    fun `a leading decimal point gets a zero and only one point is allowed`() {
        assertEquals("0.5", type(dot, d(5)))
        assertEquals("1.5", type(d(1), dot, dot, d(5)))
    }

    @Test
    fun `no leading zeros`() {
        assertEquals("7", type(d(0), d(0), d(7)))
        assertEquals("0.07", type(d(0), dot, d(0), d(7)))
    }

    @Test
    fun `decimals are capped by the unit`() {
        assertEquals("1.23", type(d(1), dot, d(2), d(3), d(4)))
        assertEquals("0.00000001", type(dot, d(0), d(0), d(0), d(0), d(0), d(0), d(0), d(1), d(5), maxDecimals = 8))
        assertEquals("5", type(d(5), dot, maxDecimals = 0))
    }

    @Test
    fun `whole part length is capped`() {
        assertEquals("123", applyKey("123", d(4), maxDecimals = 2, maxIntegerDigits = 3))
    }

    @Test
    fun `typed amounts get thousands separators but keep the typed decimals`() {
        assertEquals("0", formatTypedAmount(""))
        assertEquals("1,000", formatTypedAmount("1000"))
        assertEquals("12,345.", formatTypedAmount("12345."))
        assertEquals("0.50", formatTypedAmount("0.50"))
    }
}
