package com.verityapps.cryptowalletapp.presentation.login

import androidx.annotation.StringRes
import com.verityapps.cryptowalletapp.domain.model.AuthProvider

data class LoginUiState(
    val loadingProvider: AuthProvider? = null,
) {
    val isLoading: Boolean get() = loadingProvider != null
}

sealed interface LoginUiEvent {
    data class SignInClicked(val provider: AuthProvider) : LoginUiEvent
}

sealed interface LoginUiEffect {
    data object NavigateToHome : LoginUiEffect
    data class ShowError(@StringRes val messageRes: Int) : LoginUiEffect
}
