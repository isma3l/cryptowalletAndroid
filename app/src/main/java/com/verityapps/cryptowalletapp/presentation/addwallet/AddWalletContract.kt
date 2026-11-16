package com.verityapps.cryptowalletapp.presentation.addwallet

import com.verityapps.cryptowalletapp.domain.model.AddressError

data class AddWalletUiState(
    val address: String = "",
    val addressError: AddressError? = null,
    val submitFailed: Boolean = false,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean get() = address.isNotBlank() && !isSubmitting
}

sealed interface AddWalletUiEvent {
    data class AddressChanged(val address: String) : AddWalletUiEvent
    data object AddAddressClicked : AddWalletUiEvent
    data object TryDemoClicked : AddWalletUiEvent
}

sealed interface AddWalletUiEffect {
    data object WalletAdded : AddWalletUiEffect
}
