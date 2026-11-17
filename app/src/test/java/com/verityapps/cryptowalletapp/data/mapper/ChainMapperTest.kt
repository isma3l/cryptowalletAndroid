package com.verityapps.cryptowalletapp.data.mapper

import java.math.BigDecimal
import java.math.BigInteger
import org.junit.Assert.assertEquals
import org.junit.Test

class ChainMapperTest {

    @Test
    fun `parses hex quantities`() {
        assertEquals(BigInteger.valueOf(255), hexToBigInteger("0xff"))
        assertEquals(BigInteger.ZERO, hexToBigInteger("0x0"))
        assertEquals(BigInteger.ZERO, hexToBigInteger("0x"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects values without the 0x prefix`() {
        hexToBigInteger("ff")
    }

    @Test
    fun `converts wei to ETH dividing by 10 to the 18`() {
        assertEquals(BigDecimal.ONE, weiHexToEth("0xde0b6b3a7640000"))
        assertEquals(BigDecimal("0.4231"), weiHexToEth("0x5df27355477c000"))
        assertEquals(BigDecimal("0.000000000000000001"), weiHexToEth("0x1"))
        assertEquals(BigDecimal.ZERO, weiHexToEth("0x0"))
    }

    @Test
    fun `converts USDC from its 6 decimals, including zero-padded 32 byte values`() {
        val padded = "0x" + "0".repeat(56) + "0eee53a0"
        assertEquals(BigDecimal("250.5"), hexToBigInteger(padded).toTokenAmount(6))
    }

    @Test
    fun `keeps full precision for large balances`() {
        val wei = BigInteger("123456789012345678901234567")
        assertEquals(BigDecimal("123456789.012345678901234567"), wei.toTokenAmount(18))
    }
}
