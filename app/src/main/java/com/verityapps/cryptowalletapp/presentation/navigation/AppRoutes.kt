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
