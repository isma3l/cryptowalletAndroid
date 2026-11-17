package com.verityapps.cryptowalletapp.presentation.home

import androidx.annotation.StringRes
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.presentation.common.Trend
import java.time.Instant
import java.time.LocalDate

data class HomeUiState(
    val user: UserUi? = null,
    val hasWallet: Boolean = false,
    val isAddWalletSheetVisible: Boolean = false,
    val isStartingDemo: Boolean = false,
    val portfolio: PortfolioUi? = null,
    val markets: List<MarketItemUi> = emptyList(),
    val marketStatus: MarketStatus = MarketStatus.Loading,
)

data class PortfolioUi(
    val totalBalance: String,
    /** Absolute daily change and percentage, e.g. "$312.40 · 2.6%"; direction is in [changeTrend]. */
    val change: String,
    val changeTrend: Trend,
    val isSimulated: Boolean,
    val canTrade: Boolean,
    val assets: List<AssetCardUi>,
    val activity: List<ActivityRowUi>,
    val cachedAt: Instant?,
)

data class AssetCardUi(
    val coin: Coin,
    val name: String,
    val value: String,
    val amount: String,
    val change: String,
    val trend: Trend,
    val sparkline: List<Float>,
)

data class ActivityRowUi(
    val id: String,
    val type: ActivityType,
    val coinName: String,
    val amount: String,
    val date: ActivityDate,
    val value: String,
    val isInflow: Boolean,
)

sealed interface ActivityDate {
    data object Today : ActivityDate
    data object Yesterday : ActivityDate
    data class On(val date: LocalDate) : ActivityDate
}

data class UserUi(
    val initial: String,
    val displayName: String,
)

data class MarketItemUi(
    val coin: Coin,
    val name: String,
    val symbol: String,
    val price: String,
    val change: String,
    val trend: Trend,
    val sparkline: List<Float>,
)

sealed interface MarketStatus {
    data object Loading : MarketStatus
    data object Live : MarketStatus
    data class Cached(val lastUpdated: Instant?) : MarketStatus
}

sealed interface HomeUiEvent {
    data object AddWalletClicked : HomeUiEvent
    data object AddWalletDismissed : HomeUiEvent
    data object TryDemoClicked : HomeUiEvent
}

sealed interface HomeUiEffect {
    data class ShowError(@StringRes val messageRes: Int) : HomeUiEffect
}
