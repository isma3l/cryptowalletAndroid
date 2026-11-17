package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.domain.model.Coin
import java.math.BigDecimal
import java.math.BigInteger

/** Parses an Ethereum hex quantity ("0x1bc16d674ec80000"). "0x" alone means zero. */
fun hexToBigInteger(hex: String): BigInteger {
    require(hex.startsWith("0x") || hex.startsWith("0X")) { "Not a hex quantity: $hex" }
    val digits = hex.substring(2)
    return if (digits.isEmpty()) BigInteger.ZERO else BigInteger(digits, 16)
}

/** Converts an integer amount in the token's smallest unit (wei for ETH) to whole tokens. */
fun BigInteger.toTokenAmount(decimals: Int): BigDecimal {
    val amount = BigDecimal(this, decimals)
    return if (amount.signum() == 0) BigDecimal.ZERO else amount.stripTrailingZeros()
}

/** 1 ETH = 10^18 wei. */
fun weiHexToEth(hexWei: String): BigDecimal = hexToBigInteger(hexWei).toTokenAmount(Coin.ETH.decimals)
