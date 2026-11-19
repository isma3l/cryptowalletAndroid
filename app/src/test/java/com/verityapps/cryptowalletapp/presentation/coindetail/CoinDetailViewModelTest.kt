package com.verityapps.cryptowalletapp.presentation.coindetail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.CoinDetail
import com.verityapps.cryptowalletapp.domain.model.CoinPosition
import com.verityapps.cryptowalletapp.domain.model.PricePoint
import com.verityapps.cryptowalletapp.domain.usecase.coin.ObserveCoinDetailUseCase
import com.verityapps.cryptowalletapp.domain.usecase.coin.SetFavoriteUseCase
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CoinDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeDetail: ObserveCoinDetailUseCase = mockk {
        ChartRange.entries.forEach { range -> every { this@mockk.invoke(Coin.BTC, range) } returns flowOf(detail(range)) }
    }
    private val setFavorite: SetFavoriteUseCase = mockk { coEvery { this@mockk.invoke(any(), any()) } just runs }

    private fun viewModel() = CoinDetailViewModel(SavedStateHandle(mapOf("coin" to "BTC")), observeDetail, setFavorite)

    @Test
    fun `starts on the week range with formatted price, change and position`() = runTest {
        viewModel().uiState.test {
            val state = expectMostRecentItem()

            assertEquals(Coin.BTC, state.coin)
            assertEquals(ChartRange.WEEK, state.selectedRange)
            assertEquals("$66,420.50", state.price)
            assertEquals("$1,570.50 · 2.4%", state.rangeChange)
            assertEquals(Trend.UP, state.rangeTrend)
            assertEquals(ChartSummaryUi(start = "$64,850", end = "$66,420", low = "$64,850", high = "$66,420"), state.chartSummary)
            assertEquals(PositionUi("0.05 BTC", "$3,321.03", "$65,962.00", "$22.93", Trend.UP), state.position)
            assertTrue(state.canTrade)
            assertTrue(state.canSell)
        }
    }

    @Test
    fun `selecting a range loads that range`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            expectMostRecentItem()

            viewModel.onEvent(CoinDetailUiEvent.RangeSelected(ChartRange.YEAR))

            assertEquals(ChartRange.YEAR, awaitItem().selectedRange)
        }
    }

    @Test
    fun `toggling favorite flips the stored value`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertFalse(expectMostRecentItem().isFavorite)

            viewModel.onEvent(CoinDetailUiEvent.FavoriteToggled)

            coVerify { setFavorite(Coin.BTC, true) }
        }
    }

    @Test
    fun `no chart summary until there are at least two points`() = runTest {
        every { observeDetail(Coin.BTC, ChartRange.WEEK) } returns flowOf(detail(ChartRange.WEEK).copy(history = emptyList()))

        viewModel().uiState.test {
            assertNull(expectMostRecentItem().chartSummary)
        }
    }

    private fun detail(range: ChartRange) = CoinDetail(
        coin = Coin.BTC,
        priceUsd = BigDecimal("66420.50"),
        history = listOf(
            PricePoint(Instant.ofEpochMilli(1), BigDecimal("64850.00")),
            PricePoint(Instant.ofEpochMilli(2 + range.ordinal.toLong()), BigDecimal("66420.50")),
        ),
        rangeChangeUsd = BigDecimal("1570.50"),
        rangeChangePercent = BigDecimal("2.42"),
        isFavorite = false,
        position = CoinPosition(BigDecimal("0.05"), BigDecimal("3321.03"), BigDecimal("65962.00"), BigDecimal("22.93")),
        canTrade = true,
    )
}
