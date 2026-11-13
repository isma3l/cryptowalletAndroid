package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import com.verityapps.cryptowalletapp.data.remote.market.dto.PricePointDto
import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import java.math.BigDecimal
import java.time.Instant

/** Prices are quoted against USDT, the usual USD proxy on exchanges. */
val Coin.tickerSymbol: String get() = "${symbol}USDT"

fun coinForTicker(tickerSymbol: String): Coin? =
    Coin.entries.firstOrNull { it.tickerSymbol == tickerSymbol }

/** Returns null for symbols the app doesn't support or malformed numbers. */
fun TickerDto.toEntity(): PriceEntity? {
    val coin = coinForTicker(symbol) ?: return null
    return PriceEntity(
        coin = coin.name,
        priceUsd = lastPrice.toBigDecimalOrNull() ?: return null,
        change24hPercent = priceChangePercent.toBigDecimalOrNull() ?: return null,
        updatedAtMs = eventTimeMs,
    )
}

fun PricePointDto.toEntity(coin: Coin, range: ChartRange, fetchedAtMs: Long): PricePointEntity? =
    price.toBigDecimalOrNull()?.let {
        PricePointEntity(
            coin = coin.name,
            chartRange = range.name,
            timestampMs = timestampMs,
            priceUsd = it,
            fetchedAtMs = fetchedAtMs,
        )
    }

fun PriceEntity.toDomain(sparkline: List<BigDecimal>): MarketCoin? {
    val coin = Coin.entries.firstOrNull { it.name == this.coin } ?: return null
    return MarketCoin(
        coin = coin,
        priceUsd = priceUsd,
        change24hPercent = change24hPercent,
        sparkline = sparkline,
        updatedAt = Instant.ofEpochMilli(updatedAtMs),
    )
}
