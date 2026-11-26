package com.verityapps.cryptowalletapp.domain.usecase.trade

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderPricing
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.OrderValidator
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.OrderRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.flow.first

sealed interface PlaceOrderResult {
    data class Placed(val order: Order) : PlaceOrderResult
    data class Rejected(val error: OrderError) : PlaceOrderResult
    data class Failed(val cause: Throwable) : PlaceOrderResult
}

/**
 * Re-checks the order against the latest price and balances before storing it, so what the
 * screen showed a moment ago can't let an invalid order through.
 */
class PlaceOrderUseCase @Inject constructor(
    private val walletRepository: WalletRepository,
    private val portfolioRepository: PortfolioRepository,
    private val marketRepository: MarketRepository,
    private val orderRepository: OrderRepository,
) {
    suspend operator fun invoke(side: OrderSide, coin: Coin, amount: BigDecimal): PlaceOrderResult {
        val wallet = walletRepository.observeActiveWallet().first()
        if (wallet == null || !wallet.canTrade) return PlaceOrderResult.Rejected(OrderError.NOT_TRADABLE)
        val price = marketRepository.observeMarketOverview().first().coins.firstOrNull { it.coin == coin }?.priceUsd
            ?: return PlaceOrderResult.Rejected(OrderError.PRICE_UNAVAILABLE)
        val portfolio = portfolioRepository.observePortfolio(wallet).first()

        val quote = OrderPricing.quote(side, amount, price)
        OrderValidator.validate(
            side = side,
            amount = amount,
            quote = quote,
            cashUsd = portfolio.cashUsd ?: BigDecimal.ZERO,
            holding = portfolio.holdings[coin] ?: BigDecimal.ZERO,
        )?.let { return PlaceOrderResult.Rejected(it) }

        return orderRepository.placeOrder(wallet.id, coin, side, amount, price, quote).fold(
            onSuccess = { PlaceOrderResult.Placed(it) },
            onFailure = { PlaceOrderResult.Failed(it) },
        )
    }
}
