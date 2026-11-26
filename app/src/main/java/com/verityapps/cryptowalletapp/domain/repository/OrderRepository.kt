package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderQuote
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import java.math.BigDecimal

interface OrderRepository {
    /** Stores a simulated order; balances follow from the order history. */
    suspend fun placeOrder(
        walletId: Long,
        coin: Coin,
        side: OrderSide,
        amount: BigDecimal,
        priceUsd: BigDecimal,
        quote: OrderQuote,
    ): Result<Order>
}
