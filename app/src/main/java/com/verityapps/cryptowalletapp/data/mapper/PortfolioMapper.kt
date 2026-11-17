package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.OnchainBalanceEntity
import com.verityapps.cryptowalletapp.data.local.entity.OnchainTransferEntity
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.remote.wallet.SEPOLIA_USDC_CONTRACT
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransferDto
import com.verityapps.cryptowalletapp.domain.model.ActivityItem
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import java.time.Instant

fun OrderEntity.toDomain(): Order = Order(
    id = id,
    walletId = walletId,
    coin = Coin.valueOf(coin),
    side = OrderSide.valueOf(side),
    amount = amount,
    priceUsd = priceUsd,
    feeUsd = feeUsd,
    totalUsd = totalUsd,
    executedAt = Instant.ofEpochMilli(executedAtMs),
)

fun Order.toActivity(): ActivityItem = ActivityItem(
    id = "order-$id",
    type = if (side == OrderSide.BUY) ActivityType.BUY else ActivityType.SELL,
    coin = coin,
    amount = amount,
    valueUsd = totalUsd,
    timestamp = executedAt,
)

fun OnchainTransferEntity.toActivity(): ActivityItem = ActivityItem(
    id = "transfer-$uniqueId",
    type = ActivityType.valueOf(direction),
    coin = Coin.valueOf(coin),
    amount = amount,
    valueUsd = null,
    timestamp = Instant.ofEpochMilli(timestampMs),
)

fun onchainBalanceEntity(walletId: Long, coin: Coin, hexAmount: String, updatedAtMs: Long) = OnchainBalanceEntity(
    walletId = walletId,
    coin = coin.name,
    amount = hexToBigInteger(hexAmount).toTokenAmount(coin.decimals),
    updatedAtMs = updatedAtMs,
)

/**
 * Returns null for transfers of assets the app doesn't track (other tokens, NFTs) or without
 * an amount. The raw hex value is used instead of Alchemy's float `value` to keep full precision.
 */
fun AssetTransferDto.toEntity(walletId: Long, walletAddress: String): OnchainTransferEntity? {
    val coin = when {
        category == "external" && rawContract.address == null -> Coin.ETH
        category == "erc20" && rawContract.address.equals(SEPOLIA_USDC_CONTRACT, ignoreCase = true) -> Coin.USDC
        else -> return null
    }
    val rawValue = rawContract.value ?: return null
    val decimals = rawContract.decimal?.let { hexToBigInteger(it).toInt() } ?: coin.decimals
    val direction = if (from.equals(walletAddress, ignoreCase = true)) ActivityType.SEND else ActivityType.RECEIVE
    return OnchainTransferEntity(
        walletId = walletId,
        uniqueId = uniqueId,
        coin = coin.name,
        direction = direction.name,
        amount = hexToBigInteger(rawValue).toTokenAmount(decimals),
        timestampMs = Instant.parse(metadata.blockTimestamp).toEpochMilli(),
    )
}
