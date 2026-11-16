package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity
import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoOrderDto
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderPricing
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import java.math.BigDecimal
import java.time.Instant

fun WalletEntity.toDomain(): Wallet = Wallet(
    id = id,
    type = WalletType.valueOf(type),
    address = address,
    startingCashUsd = startingCashUsd,
    createdAt = Instant.ofEpochMilli(createdAtMs),
)

/** Fails loudly on bad seed data: silently dropping an order would leave wrong balances. */
fun DemoOrderDto.toEntity(walletId: Long, nowMs: Long): OrderEntity {
    val coin = Coin.valueOf(coin)
    val side = OrderSide.valueOf(side)
    val amount = BigDecimal(amount)
    val price = BigDecimal(price)
    val quote = OrderPricing.quote(side, amount, price)
    return OrderEntity(
        walletId = walletId,
        coin = coin.name,
        side = side.name,
        amount = amount,
        priceUsd = price,
        feeUsd = quote.feeUsd,
        totalUsd = quote.totalUsd,
        executedAtMs = nowMs - minutesAgo * MILLIS_PER_MINUTE,
    )
}

private const val MILLIS_PER_MINUTE = 60_000L
