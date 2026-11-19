package com.verityapps.cryptowalletapp.presentation.coindetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.core.common.format.formatCryptoAmount
import com.verityapps.cryptowalletapp.core.common.format.formatPercent
import com.verityapps.cryptowalletapp.core.common.format.formatPrice
import com.verityapps.cryptowalletapp.core.common.format.formatUsd
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.CoinDetail
import com.verityapps.cryptowalletapp.domain.model.CoinPosition
import com.verityapps.cryptowalletapp.domain.usecase.coin.ObserveCoinDetailUseCase
import com.verityapps.cryptowalletapp.domain.usecase.coin.SetFavoriteUseCase
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.presentation.common.toTrend
import com.verityapps.cryptowalletapp.presentation.navigation.CoinDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CoinDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCoinDetail: ObserveCoinDetailUseCase,
    private val setFavorite: SetFavoriteUseCase,
) : ViewModel() {

    private val coin: Coin = Coin.valueOf(requireNotNull(savedStateHandle.get<String>(CoinDetailRoute.ARG_COIN)))
    private val selectedRange = MutableStateFlow(ChartRange.WEEK)

    val uiState: StateFlow<CoinDetailUiState> = selectedRange
        .flatMapLatest { range -> observeCoinDetail(coin, range).map { it.toUi(range) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = CoinDetailUiState(coin = coin),
        )

    fun onEvent(event: CoinDetailUiEvent) {
        when (event) {
            is CoinDetailUiEvent.RangeSelected -> selectedRange.value = event.range
            CoinDetailUiEvent.FavoriteToggled -> viewModelScope.launch {
                setFavorite(coin, favorite = !uiState.value.isFavorite)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

private fun CoinDetail.toUi(range: ChartRange): CoinDetailUiState {
    val prices = history.map { it.priceUsd }
    val change = rangeChangeUsd
    val displayedPercent = rangeChangePercent?.setScale(1, RoundingMode.HALF_EVEN)
    return CoinDetailUiState(
        coin = coin,
        price = priceUsd?.let(::formatUsd),
        selectedRange = range,
        rangeChange = if (change != null && displayedPercent != null) {
            "${formatUsd(change.abs())} · ${formatPercent(displayedPercent)}"
        } else {
            null
        },
        rangeTrend = change?.toTrend() ?: Trend.FLAT,
        chart = history.map { ChartPointUi(it.timestamp, it.priceUsd.toFloat(), formatPrice(it.priceUsd)) },
        chartSummary = if (prices.size >= 2) {
            ChartSummaryUi(
                start = formatPrice(prices.first()),
                end = formatPrice(prices.last()),
                low = formatPrice(prices.min()),
                high = formatPrice(prices.max()),
            )
        } else {
            null
        },
        isFavorite = isFavorite,
        position = position?.toUi(coin),
        canTrade = canTrade,
        canSell = canTrade && position != null,
    )
}

private fun CoinPosition.toUi(coin: Coin) = PositionUi(
    holdings = formatCryptoAmount(amount, coin.symbol),
    value = formatUsd(valueUsd),
    averageBuyPrice = averageBuyPriceUsd?.let(::formatUsd),
    profitLoss = profitLossUsd?.let { formatUsd(it.abs()) },
    profitTrend = profitLossUsd?.toTrend() ?: Trend.FLAT,
)
