package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

enum class OrderSide { BUY, SELL }

data class Order(
    val id: Long,
    val walletId: Long,
    val coin: Coin,
    val side: OrderSide,
    val amount: BigDecimal,
    val priceUsd: BigDecimal,
    val feeUsd: BigDecimal,
    /** Cash that left the account for a buy, or arrived for a sell, fee included. */
    val totalUsd: BigDecimal,
    val executedAt: Instant,
)

data class OrderQuote(
    val grossUsd: BigDecimal,
    val feeUsd: BigDecimal,
    val totalUsd: BigDecimal,
)

object OrderPricing {
    val FEE_RATE: BigDecimal = BigDecimal("0.001")

    /** Buys pay the fee on top of the gross; sells receive the gross minus the fee. */
    fun quote(side: OrderSide, amount: BigDecimal, priceUsd: BigDecimal): OrderQuote {
        val gross = amount.multiply(priceUsd).setScale(2, RoundingMode.HALF_EVEN)
        val fee = gross.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP)
        val total = when (side) {
            OrderSide.BUY -> gross + fee
            OrderSide.SELL -> gross - fee
        }
        return OrderQuote(grossUsd = gross, feeUsd = fee, totalUsd = total)
    }
}
