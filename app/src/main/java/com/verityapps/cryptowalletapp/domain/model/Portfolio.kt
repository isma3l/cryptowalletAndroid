package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.time.Instant

enum class ActivityType { BUY, SELL, RECEIVE, SEND }

data class ActivityItem(
    val id: String,
    val type: ActivityType,
    val coin: Coin,
    val amount: BigDecimal,
    /** Cash moved by a simulated order, fee included; null for on-chain transfers. */
    val valueUsd: BigDecimal?,
    val timestamp: Instant,
)

/** What a wallet holds, before it's valued at market prices. */
data class Portfolio(
    val wallet: Wallet,
    /** Only the simulated account holds cash. */
    val cashUsd: BigDecimal?,
    val holdings: Map<Coin, BigDecimal>,
    /** Cost of the current holdings; only known for the simulated account. */
    val costBasisUsd: Map<Coin, BigDecimal>,
    /** Newest first. */
    val activity: List<ActivityItem>,
    /** Set when the data comes from the local cache because the network refresh failed. */
    val cachedAt: Instant?,
)

data class AssetPosition(
    val coin: Coin,
    val amount: BigDecimal,
    val valueUsd: BigDecimal,
    val priceUsd: BigDecimal,
    val change24hPercent: BigDecimal,
    val sparkline: List<BigDecimal>,
)

data class PortfolioSummary(
    val wallet: Wallet,
    val totalUsd: BigDecimal,
    val change24hUsd: BigDecimal,
    val change24hPercent: BigDecimal,
    val cashUsd: BigDecimal?,
    val assets: List<AssetPosition>,
    val recentActivity: List<ActivityItem>,
    val cachedAt: Instant?,
)
