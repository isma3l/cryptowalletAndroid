package com.verityapps.cryptowalletapp.core.common.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

// Amounts are always USD, so the format is pinned to en-US instead of the device locale.
private val UsdLocale: Locale = Locale.US

fun formatUsd(amount: BigDecimal): String {
    val format = NumberFormat.getCurrencyInstance(UsdLocale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
        roundingMode = RoundingMode.HALF_EVEN
    }
    return format.format(amount)
}

fun formatSignedUsd(amount: BigDecimal): String {
    val sign = if (amount.signum() > 0) "+" else ""
    return sign + formatUsd(amount)
}

fun formatCryptoAmount(
    amount: BigDecimal,
    symbol: String,
    maxFractionDigits: Int = 8,
): String {
    val format = DecimalFormat("#,##0", DecimalFormatSymbols(UsdLocale)).apply {
        maximumFractionDigits = maxFractionDigits
        roundingMode = RoundingMode.DOWN
    }
    return "${format.format(amount)} $symbol"
}

/** Formats the magnitude only; callers show direction with an arrow and color. */
fun formatPercent(percent: BigDecimal): String {
    val format = DecimalFormat("#,##0.0", DecimalFormatSymbols(UsdLocale)).apply {
        roundingMode = RoundingMode.HALF_EVEN
    }
    return format.format(percent.abs()) + "%"
}

/** Large prices drop the cents so they fit in list rows ($66,420); small ones keep them ($1.00). */
fun formatPrice(price: BigDecimal): String {
    val fractionDigits = if (price.abs() >= BigDecimal(1_000)) 0 else 2
    val format = NumberFormat.getCurrencyInstance(UsdLocale).apply {
        minimumFractionDigits = fractionDigits
        maximumFractionDigits = fractionDigits
        roundingMode = RoundingMode.HALF_EVEN
    }
    return format.format(price)
}

/** Fixed number of decimals, rounded down, e.g. "0.007520 BTC" so amounts line up while typing. */
fun formatCryptoFixed(amount: BigDecimal, symbol: String, fractionDigits: Int): String {
    val format = DecimalFormat("#,##0", DecimalFormatSymbols(UsdLocale)).apply {
        minimumFractionDigits = fractionDigits
        maximumFractionDigits = fractionDigits
        roundingMode = RoundingMode.DOWN
    }
    return "${format.format(amount)} $symbol"
}
