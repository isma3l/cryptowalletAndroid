package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.core.common.di.ApplicationScope
import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.data.local.dao.MarketDao
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import com.verityapps.cryptowalletapp.data.mapper.tickerSymbol
import com.verityapps.cryptowalletapp.data.mapper.toDomain
import com.verityapps.cryptowalletapp.data.mapper.toEntity
import com.verityapps.cryptowalletapp.data.remote.market.MarketRemoteDataSource
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.PricePoint
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch

@Singleton
class MarketRepositoryImpl @Inject constructor(
    private val remote: MarketRemoteDataSource,
    private val dao: MarketDao,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @ApplicationScope applicationScope: CoroutineScope,
) : MarketRepository {

    // One live stream shared by every screen, so they all show the same prices.
    private val sharedOverview: Flow<MarketOverview> = channelFlow {
        val isLive = MutableStateFlow(false)
        Coin.entries.forEach { coin -> launch { refreshHistory(coin, ChartRange.DAY) } }
        launch { streamPricesIntoCache(isLive) }

        combine(
            dao.observePrices(),
            dao.observePricePoints(ChartRange.DAY.name),
            isLive,
        ) { prices, points, live -> toOverview(prices, points, live) }
            .collect { send(it) }
    }
        .flowOn(ioDispatcher)
        .shareIn(applicationScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), replay = 1)

    override fun observeMarketOverview(): Flow<MarketOverview> = sharedOverview

    private suspend fun streamPricesIntoCache(isLive: MutableStateFlow<Boolean>) {
        remote.observeTickers()
            .retryWhen { cause, attempt ->
                if (cause is CancellationException) return@retryWhen false
                isLive.value = false
                delay(retryDelayMs(attempt))
                true
            }
            .collect { tickers ->
                dao.upsertPrices(tickers.mapNotNull { it.toEntity() })
                isLive.value = true
            }
    }

    override fun observePriceHistory(coin: Coin, range: ChartRange): Flow<List<PricePoint>> = channelFlow {
        launch { refreshHistory(coin, range) }
        dao.observePricePoints(coin.name, range.name)
            .map { points -> points.map { PricePoint(Instant.ofEpochMilli(it.timestampMs), it.priceUsd) } }
            .collect { send(it) }
    }.flowOn(ioDispatcher)

    private suspend fun refreshHistory(coin: Coin, range: ChartRange) {
        val now = clock.millis()
        val lastFetch = dao.lastHistoryFetchMs(coin.name, range.name)
        if (lastFetch != null && now - lastFetch < historyTtlMs(range)) return
        try {
            val points = remote.getPriceHistory(coin.tickerSymbol, range)
                .mapNotNull { it.toEntity(coin, range, fetchedAtMs = now) }
            if (points.isNotEmpty()) dao.replacePricePoints(coin.name, range.name, points)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Keep whatever history is cached; the next subscription retries.
        }
    }

    /** Longer ranges change slowly, so their cache stays valid for longer. */
    private fun historyTtlMs(range: ChartRange): Long = when (range) {
        ChartRange.DAY -> HISTORY_TTL_MS
        ChartRange.WEEK -> HISTORY_TTL_MS * 4
        ChartRange.MONTH, ChartRange.YEAR, ChartRange.ALL -> HISTORY_TTL_MS * 24
    }

    private fun toOverview(
        prices: List<PriceEntity>,
        points: List<PricePointEntity>,
        isLive: Boolean,
    ): MarketOverview {
        val pointsByCoin = points.groupBy { it.coin }
        val coins = prices
            .mapNotNull { price ->
                price.toDomain(sparkline = pointsByCoin[price.coin].orEmpty().map { it.priceUsd })
            }
            .sortedBy { it.coin.ordinal }
        return MarketOverview(
            coins = coins,
            isLive = isLive,
            lastUpdated = prices.maxOfOrNull { it.updatedAtMs }?.let(Instant::ofEpochMilli),
        )
    }

    private fun retryDelayMs(attempt: Long): Long =
        (INITIAL_RETRY_DELAY_MS shl attempt.coerceAtMost(5).toInt()).coerceAtMost(MAX_RETRY_DELAY_MS)

    companion object {
        const val HISTORY_TTL_MS = 15 * 60 * 1000L
        const val INITIAL_RETRY_DELAY_MS = 1_000L
        const val MAX_RETRY_DELAY_MS = 30_000L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
