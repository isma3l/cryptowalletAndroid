package com.verityapps.cryptowalletapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.common.format.formatCryptoAmount
import com.verityapps.cryptowalletapp.core.common.format.formatPercent
import com.verityapps.cryptowalletapp.core.common.format.formatPrice
import com.verityapps.cryptowalletapp.core.common.format.formatSignedUsd
import com.verityapps.cryptowalletapp.core.common.format.formatUsd
import com.verityapps.cryptowalletapp.domain.model.ActivityItem
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.AssetPosition
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.PortfolioSummary
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.usecase.auth.ObserveCurrentUserUseCase
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.domain.usecase.portfolio.ObservePortfolioSummaryUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.ObserveActiveWalletUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.StartDemoAccountUseCase
import com.verityapps.cryptowalletapp.presentation.common.toTrend
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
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
    observePortfolioSummary: ObservePortfolioSummaryUseCase,
    private val startDemoAccount: StartDemoAccountUseCase,
    private val clock: Clock,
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
            observePortfolioSummary(),
            localState,
        ) { user, wallet, overview, summary, local ->
            HomeUiState(
                user = user?.toUi(),
                hasWallet = wallet != null,
                isAddWalletSheetVisible = local.isAddWalletSheetVisible,
                isStartingDemo = local.isStartingDemo,
                portfolio = summary?.toUi(today = LocalDate.now(clock), zone = clock.zone),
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

private fun PortfolioSummary.toUi(today: LocalDate, zone: ZoneId) = PortfolioUi(
    totalBalance = formatUsd(totalUsd),
    change = "${formatUsd(change24hUsd.abs())} · ${formatPercent(change24hPercent)}",
    changeTrend = change24hUsd.toTrend(),
    isSimulated = wallet.type == WalletType.DEMO,
    canTrade = wallet.canTrade,
    assets = assets.map { it.toUi() },
    activity = recentActivity.map { it.toUi(today, zone) },
    cachedAt = cachedAt,
)

private fun AssetPosition.toUi(): AssetCardUi {
    val displayedChange = change24hPercent.setScale(1, RoundingMode.HALF_EVEN)
    return AssetCardUi(
        coin = coin,
        name = coin.displayName,
        value = formatUsd(valueUsd),
        amount = formatCryptoAmount(amount, coin.symbol),
        change = formatPercent(displayedChange),
        trend = displayedChange.toTrend(),
        sparkline = sparkline.map { it.toFloat() },
    )
}

private fun ActivityItem.toUi(today: LocalDate, zone: ZoneId): ActivityRowUi {
    val isInflow = type == ActivityType.SELL || type == ActivityType.RECEIVE
    val value = when (type) {
        ActivityType.BUY, ActivityType.SELL ->
            formatSignedUsd(valueUsd?.let { if (isInflow) it else it.negate() } ?: BigDecimal.ZERO)
        ActivityType.RECEIVE -> "+" + formatCryptoAmount(amount, coin.symbol)
        ActivityType.SEND -> "-" + formatCryptoAmount(amount, coin.symbol)
    }
    val date = timestamp.atZone(zone).toLocalDate()
    return ActivityRowUi(
        id = id,
        type = type,
        coinName = coin.displayName,
        amount = formatCryptoAmount(amount, coin.symbol),
        date = when (date) {
            today -> ActivityDate.Today
            today.minusDays(1) -> ActivityDate.Yesterday
            else -> ActivityDate.On(date)
        },
        value = value,
        isInflow = isInflow,
    )
}

private fun MarketOverview.toStatus(): MarketStatus = when {
    isLive -> MarketStatus.Live
    coins.isEmpty() -> MarketStatus.Loading
    else -> MarketStatus.Cached(lastUpdated)
}
