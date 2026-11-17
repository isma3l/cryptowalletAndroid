package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object PortfolioValuation {

    /**
     * Values each holding at the current market price. The 24h change of a position is derived
     * from its price change: a value V after a change of c% was V / (1 + c/100) a day ago.
     * Coins without a market price yet are left out rather than valued at zero.
     */
    fun summarize(portfolio: Portfolio, markets: List<MarketCoin>, recentActivityLimit: Int): PortfolioSummary {
        val marketsByCoin = markets.associateBy { it.coin }
        val assets = portfolio.holdings
            .filterValues { it.signum() > 0 }
            .mapNotNull { (coin, amount) ->
                val market = marketsByCoin[coin] ?: return@mapNotNull null
                AssetPosition(
                    coin = coin,
                    amount = amount,
                    valueUsd = (amount * market.priceUsd).setScale(2, RoundingMode.HALF_UP),
                    priceUsd = market.priceUsd,
                    change24hPercent = market.change24hPercent,
                    sparkline = market.sparkline,
                )
            }
            .sortedBy { it.coin.ordinal }

        val assetsValue = assets.fold(BigDecimal.ZERO) { sum, asset -> sum + asset.valueUsd }
        val change = assets.fold(BigDecimal.ZERO) { sum, asset -> sum + dailyChange(asset) }
            .setScale(2, RoundingMode.HALF_EVEN)
        val total = assetsValue + (portfolio.cashUsd ?: BigDecimal.ZERO)
        val previousTotal = total - change
        val changePercent = if (previousTotal.signum() == 0) {
            BigDecimal.ZERO
        } else {
            change.divide(previousTotal, MathContext.DECIMAL64).movePointRight(2).setScale(2, RoundingMode.HALF_EVEN)
        }

        return PortfolioSummary(
            wallet = portfolio.wallet,
            totalUsd = total.setScale(2, RoundingMode.HALF_EVEN),
            change24hUsd = change,
            change24hPercent = changePercent,
            cashUsd = portfolio.cashUsd,
            assets = assets,
            recentActivity = portfolio.activity.take(recentActivityLimit),
            cachedAt = portfolio.cachedAt,
        )
    }

    private fun dailyChange(asset: AssetPosition): BigDecimal {
        val factor = BigDecimal.ONE + asset.change24hPercent.movePointLeft(2)
        if (factor.signum() <= 0) return BigDecimal.ZERO
        val previousValue = asset.valueUsd.divide(factor, MathContext.DECIMAL64)
        return asset.valueUsd - previousValue
    }
}
