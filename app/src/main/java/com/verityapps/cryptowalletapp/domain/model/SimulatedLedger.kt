package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.math.MathContext

data class SimulatedBalances(
    val cashUsd: BigDecimal,
    val holdings: Map<Coin, BigDecimal>,
    /** What the current holdings cost, fees included, using the average cost method. */
    val costBasisUsd: Map<Coin, BigDecimal>,
)

/** Balances are derived from the order history, so they can never drift from it. */
object SimulatedLedger {

    fun balances(startingCashUsd: BigDecimal, orders: List<Order>): SimulatedBalances {
        var cash = startingCashUsd
        val holdings = mutableMapOf<Coin, BigDecimal>()
        val costBasis = mutableMapOf<Coin, BigDecimal>()
        orders.sortedWith(compareBy<Order> { it.executedAt }.thenBy { it.id }).forEach { order ->
            val held = holdings[order.coin] ?: BigDecimal.ZERO
            val cost = costBasis[order.coin] ?: BigDecimal.ZERO
            when (order.side) {
                OrderSide.BUY -> {
                    cash -= order.totalUsd
                    holdings[order.coin] = held + order.amount
                    costBasis[order.coin] = cost + order.totalUsd
                }
                OrderSide.SELL -> {
                    cash += order.totalUsd
                    val remaining = held - order.amount
                    holdings[order.coin] = remaining
                    // Selling keeps the average price: the remaining cost shrinks in proportion.
                    costBasis[order.coin] = if (held.signum() == 0 || remaining.signum() <= 0) {
                        BigDecimal.ZERO
                    } else {
                        cost.multiply(remaining).divide(held, MathContext.DECIMAL64)
                    }
                }
            }
        }
        val held = holdings.filterValues { it.signum() != 0 }
        return SimulatedBalances(
            cashUsd = cash,
            holdings = held,
            costBasisUsd = costBasis.filterKeys { it in held },
        )
    }
}
