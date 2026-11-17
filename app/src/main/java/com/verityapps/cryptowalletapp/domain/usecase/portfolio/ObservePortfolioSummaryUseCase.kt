package com.verityapps.cryptowalletapp.domain.usecase.portfolio

import com.verityapps.cryptowalletapp.domain.model.PortfolioSummary
import com.verityapps.cryptowalletapp.domain.model.PortfolioValuation
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** The active wallet valued at live prices; null while there's no wallet. */
class ObservePortfolioSummaryUseCase @Inject constructor(
    private val walletRepository: WalletRepository,
    private val portfolioRepository: PortfolioRepository,
    private val marketRepository: MarketRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<PortfolioSummary?> =
        walletRepository.observeActiveWallet().flatMapLatest { wallet ->
            if (wallet == null) {
                flowOf(null)
            } else {
                combine(
                    portfolioRepository.observePortfolio(wallet),
                    marketRepository.observeMarketOverview(),
                ) { portfolio, overview ->
                    PortfolioValuation.summarize(portfolio, overview.coins, RECENT_ACTIVITY_LIMIT)
                }
            }
        }

    companion object {
        const val RECENT_ACTIVITY_LIMIT = 4
    }
}
