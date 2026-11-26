package com.verityapps.cryptowalletapp.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object HomeRoute

@Serializable
data class CoinDetailRoute(val coin: String) {
    companion object {
        /** Name of the argument in SavedStateHandle; must match the property above. */
        const val ARG_COIN = "coin"
    }
}

/** [coin] is null when the trade starts from Home; the screen then picks a default. */
@Serializable
data class TradeRoute(val side: String, val coin: String? = null) {
    companion object {
        const val ARG_SIDE = "side"
        const val ARG_COIN = "coin"
    }
}
