package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class OrderError {
    EMPTY,
    BELOW_MINIMUM,
    INSUFFICIENT_CASH,
    INSUFFICIENT_HOLDINGS,
    NOT_TRADABLE,
    PRICE_UNAVAILABLE,
}

/** Simulated orders are rounded down to this many decimals: 8 at most, fewer for USDC. */
val Coin.tradeDecimals: Int get() = minOf(decimals, 8)

object TradeCalculator {

    /**
     * Crypto amount for a USD figure typed by the user. For a buy it's what the user pays,
     * fee included; for a sell it's what the user receives, fee already taken.
     * Rounds down so the order never costs more, or sells more, than asked.
     */
    fun amountForUsd(side: OrderSide, usd: BigDecimal, priceUsd: BigDecimal, coin: Coin): BigDecimal {
        if (usd.signum() <= 0 || priceUsd.signum() <= 0) return BigDecimal.ZERO
        val feeFactor = when (side) {
            OrderSide.BUY -> BigDecimal.ONE + OrderPricing.FEE_RATE
            OrderSide.SELL -> BigDecimal.ONE - OrderPricing.FEE_RATE
        }
        val gross = usd.divide(feeFactor, MathContext.DECIMAL64)
        return gross.divide(priceUsd, coin.tradeDecimals, RoundingMode.DOWN)
    }

    /** The largest buy whose total, fee and cent rounding included, fits in [cashUsd]. */
    fun maxBuyAmount(cashUsd: BigDecimal, priceUsd: BigDecimal, coin: Coin): BigDecimal {
        var amount = amountForUsd(OrderSide.BUY, cashUsd, priceUsd, coin)
        val step = BigDecimal.ONE.movePointLeft(coin.tradeDecimals)
        while (amount.signum() > 0 && OrderPricing.quote(OrderSide.BUY, amount, priceUsd).totalUsd > cashUsd) {
            amount -= step
        }
        return amount.max(BigDecimal.ZERO)
    }

    /** [fraction] of the available cash (buy) or holdings (sell); 1 means everything. */
    fun amountForFraction(
        side: OrderSide,
        fraction: BigDecimal,
        cashUsd: BigDecimal,
        holding: BigDecimal,
        priceUsd: BigDecimal,
        coin: Coin,
    ): BigDecimal = when (side) {
        OrderSide.BUY -> maxBuyAmount(cashUsd.multiply(fraction), priceUsd, coin)
        OrderSide.SELL -> if (fraction.compareTo(BigDecimal.ONE) == 0) {
            holding
        } else {
            holding.multiply(fraction).setScale(coin.tradeDecimals, RoundingMode.DOWN)
        }
    }
}

object OrderValidator {
    val MIN_ORDER_USD: BigDecimal = BigDecimal("1.00")

    fun validate(
        side: OrderSide,
        amount: BigDecimal,
        quote: OrderQuote,
        cashUsd: BigDecimal,
        holding: BigDecimal,
    ): OrderError? = when {
        amount.signum() <= 0 -> OrderError.EMPTY
        quote.grossUsd < MIN_ORDER_USD -> OrderError.BELOW_MINIMUM
        side == OrderSide.BUY && quote.totalUsd > cashUsd -> OrderError.INSUFFICIENT_CASH
        side == OrderSide.SELL && amount > holding -> OrderError.INSUFFICIENT_HOLDINGS
        else -> null
    }
}
