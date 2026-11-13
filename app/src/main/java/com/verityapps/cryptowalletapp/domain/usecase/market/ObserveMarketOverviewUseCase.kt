package com.verityapps.cryptowalletapp.domain.usecase.market

import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMarketOverviewUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
) {
    operator fun invoke(): Flow<MarketOverview> = marketRepository.observeMarketOverview()
}
