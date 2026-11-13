package com.verityapps.cryptowalletapp.domain.usecase.market

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveMarketOverviewUseCaseTest {

    @Test
    fun `emits the repository overview`() = runTest {
        val overview = MarketOverview(coins = emptyList(), isLive = true, lastUpdated = null)
        val repository: MarketRepository = mockk {
            every { observeMarketOverview() } returns flowOf(overview)
        }

        ObserveMarketOverviewUseCase(repository)().test {
            assertEquals(overview, awaitItem())
            awaitComplete()
        }
    }
}
