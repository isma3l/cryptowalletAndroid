package com.verityapps.cryptowalletapp.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.usecase.auth.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginUiEffect>(Channel.BUFFERED)
    val effects: Flow<LoginUiEffect> = _effects.receiveAsFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.SignInClicked -> signIn(event.provider)
        }
    }

    private fun signIn(provider: AuthProvider) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(loadingProvider = provider) }
        viewModelScope.launch {
            signInUseCase(provider)
                .onSuccess { _effects.send(LoginUiEffect.NavigateToHome) }
                .onFailure { _effects.send(LoginUiEffect.ShowError(R.string.login_error)) }
            _uiState.update { it.copy(loadingProvider = null) }
        }
    }
}
