package com.verityapps.cryptowalletapp.data.remote.market

import com.verityapps.cryptowalletapp.data.remote.market.dto.TickerDto
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Random

/**
 * Moves each price by a small Gaussian step per tick. The 24h change is measured against
 * an opening price derived from the fixture, so the first tick reproduces the fixture values.
 */
class RandomWalkPriceSimulator(
    markets: List<MarketFixture>,
    private val random: Random,
) {
    private class State(
        val symbol: String,
        val open: BigDecimal,
        var price: BigDecimal,
        val volatility: Double,
    )

    private val states = markets.map { market ->
        val base = BigDecimal(market.basePrice)
        val changeFactor = BigDecimal.ONE + BigDecimal(market.priceChangePercent24h).movePointLeft(2)
        State(
            symbol = market.symbol,
            open = base.divide(changeFactor, MathContext.DECIMAL64),
            price = base,
            volatility = market.volatility.toDouble(),
        )
    }

    private var started = false

    fun next(eventTimeMs: Long): List<TickerDto> {
        if (started) states.forEach(::step) else started = true
        return states.map { state ->
            TickerDto(
                symbol = state.symbol,
                lastPrice = state.price.toPlainString(),
                priceChangePercent = changePercent(state).toPlainString(),
                eventTimeMs = eventTimeMs,
            )
        }
    }

    private fun step(state: State) {
        if (state.volatility == 0.0) return
        val factor = BigDecimal.valueOf(1 + state.volatility * random.nextGaussian())
        val next = state.price.multiply(factor).setScale(state.price.scale(), RoundingMode.HALF_EVEN)
        if (next.signum() > 0) state.price = next
    }

    private fun changePercent(state: State): BigDecimal =
        (state.price - state.open)
            .divide(state.open, MathContext.DECIMAL64)
            .movePointRight(2)
            .setScale(2, RoundingMode.HALF_EVEN)
}
