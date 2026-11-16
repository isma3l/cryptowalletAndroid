package com.verityapps.cryptowalletapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.common.format.formatPercent
import com.verityapps.cryptowalletapp.core.common.format.formatPrice
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.usecase.auth.ObserveCurrentUserUseCase
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.ObserveActiveWalletUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.StartDemoAccountUseCase
import com.verityapps.cryptowalletapp.presentation.common.toTrend
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    observeMarketOverview: ObserveMarketOverviewUseCase,
    observeActiveWallet: ObserveActiveWalletUseCase,
    private val startDemoAccount: StartDemoAccountUseCase,
) : ViewModel() {

    private data class LocalState(
        val isAddWalletSheetVisible: Boolean = false,
        val isStartingDemo: Boolean = false,
    )

    private val localState = MutableStateFlow(LocalState())

    private val _effects = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effects: Flow<HomeUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<HomeUiState> =
        combine(
            observeCurrentUser(),
            observeActiveWallet(),
            observeMarketOverview(),
            localState,
        ) { user, wallet, overview, local ->
            HomeUiState(
                user = user?.toUi(),
                hasWallet = wallet != null,
                isAddWalletSheetVisible = local.isAddWalletSheetVisible,
                isStartingDemo = local.isStartingDemo,
                markets = overview.coins.map { it.toUi() },
                marketStatus = overview.toStatus(),
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = HomeUiState(),
        )

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.AddWalletClicked -> localState.update { it.copy(isAddWalletSheetVisible = true) }
            HomeUiEvent.AddWalletDismissed -> localState.update { it.copy(isAddWalletSheetVisible = false) }
            HomeUiEvent.TryDemoClicked -> startDemo()
        }
    }

    private fun startDemo() {
        if (localState.value.isStartingDemo) return
        localState.update { it.copy(isStartingDemo = true) }
        viewModelScope.launch {
            startDemoAccount().onFailure { _effects.send(HomeUiEffect.ShowError(R.string.demo_error)) }
            localState.update { it.copy(isStartingDemo = false) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

private fun User.toUi() = UserUi(
    initial = displayName.firstOrNull()?.uppercase().orEmpty(),
    displayName = displayName,
)

private fun MarketCoin.toUi(): MarketItemUi {
    // Trend follows the displayed value, so "0.0%" never gets an arrow.
    val displayedChange = change24hPercent.setScale(1, RoundingMode.HALF_EVEN)
    return MarketItemUi(
        coin = coin,
        name = coin.displayName,
        symbol = coin.symbol,
        price = formatPrice(priceUsd),
        change = formatPercent(displayedChange),
        trend = displayedChange.toTrend(),
        sparkline = sparkline.map { it.toFloat() },
    )
}

private fun MarketOverview.toStatus(): MarketStatus = when {
    isLive -> MarketStatus.Live
    coins.isEmpty() -> MarketStatus.Loading
    else -> MarketStatus.Cached(lastUpdated)
}
