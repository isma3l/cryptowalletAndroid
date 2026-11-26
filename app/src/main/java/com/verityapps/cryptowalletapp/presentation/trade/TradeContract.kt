package com.verityapps.cryptowalletapp.presentation.trade

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderSide

enum class InputUnit { USD, COIN }

data class TradeUiState(
    val side: OrderSide,
    val coin: Coin,
    val inputUnit: InputUnit = InputUnit.USD,
    /** The big number, e.g. "$500" or "0.0075 BTC". */
    val amount: String = "$0",
    /** The other unit, e.g. "≈ 0.007520 BTC". */
    val equivalent: String? = null,
    /** "$8,412.30" for a buy, "0.05 BTC" for a sell. */
    val available: String? = null,
    val price: String? = null,
    val fee: String? = null,
    /** Crypto amount on the confirm button, e.g. "0.007520 BTC". */
    val orderAmount: String? = null,
    val error: OrderError? = null,
    val isTradable: Boolean = true,
    val isSubmitting: Boolean = false,
    val canConfirm: Boolean = false,
)

sealed interface TradeUiEvent {
    data class SideSelected(val side: OrderSide) : TradeUiEvent
    data class CoinSelected(val coin: Coin) : TradeUiEvent
    data class KeyPressed(val key: KeypadKey) : TradeUiEvent
    data class FractionSelected(val percent: Int) : TradeUiEvent
    data object UnitToggled : TradeUiEvent
    data object ConfirmClicked : TradeUiEvent
}

sealed interface TradeUiEffect {
    data object OrderPlaced : TradeUiEffect
    data object ShowFailure : TradeUiEffect
}
