package com.verityapps.cryptowalletapp.domain.usecase.coin

import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.CoinDetail
import com.verityapps.cryptowalletapp.domain.model.CoinPosition
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.PricePoint
import com.verityapps.cryptowalletapp.domain.repository.FavoritesRepository
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObserveCoinDetailUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
    private val walletRepository: WalletRepository,
    private val portfolioRepository: PortfolioRepository,
    private val favoritesRepository: FavoritesRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(coin: Coin, range: ChartRange): Flow<CoinDetail> {
        val market = marketRepository.observeMarketOverview()
            .map { overview -> overview.coins.firstOrNull { it.coin == coin } }
            .distinctUntilChanged()
        val portfolio = walletRepository.observeActiveWallet().flatMapLatest { wallet ->
            if (wallet == null) flowOf(null) else portfolioRepository.observePortfolio(wallet)
        }
        return combine(
            market,
            marketRepository.observePriceHistory(coin, range),
            portfolio,
            favoritesRepository.observeIsFavorite(coin),
        ) { marketCoin, history, currentPortfolio, isFavorite ->
            build(coin, marketCoin, history, currentPortfolio, isFavorite)
        }
    }

    private fun build(
        coin: Coin,
        market: MarketCoin?,
        history: List<PricePoint>,
        portfolio: Portfolio?,
        isFavorite: Boolean,
    ): CoinDetail {
        val price = market?.priceUsd
        val chart = if (market != null && history.isNotEmpty() && market.updatedAt > history.last().timestamp) {
            history + PricePoint(market.updatedAt, market.priceUsd)
        } else {
            history
        }
        val start = chart.firstOrNull()?.priceUsd
        val change = if (price != null && start != null) price - start else null
        val changePercent = if (change != null && start != null && start.signum() != 0) {
            change.divide(start, MathContext.DECIMAL64).movePointRight(2).setScale(2, RoundingMode.HALF_EVEN)
        } else {
            null
        }
        return CoinDetail(
            coin = coin,
            priceUsd = price,
            history = chart,
            rangeChangeUsd = change,
            rangeChangePercent = changePercent,
            isFavorite = isFavorite,
            position = position(coin, price, portfolio),
            canTrade = portfolio?.wallet?.canTrade == true,
        )
    }

    private fun position(coin: Coin, price: BigDecimal?, portfolio: Portfolio?): CoinPosition? {
        val amount = portfolio?.holdings?.get(coin)?.takeIf { it.signum() > 0 } ?: return null
        if (price == null) return null
        val value = (amount * price).setScale(2, RoundingMode.HALF_UP)
        val cost = portfolio.costBasisUsd[coin]
        return CoinPosition(
            amount = amount,
            valueUsd = value,
            averageBuyPriceUsd = cost?.divide(amount, 2, RoundingMode.HALF_UP),
            profitLossUsd = cost?.let { (value - it).setScale(2, RoundingMode.HALF_UP) },
        )
    }
}
