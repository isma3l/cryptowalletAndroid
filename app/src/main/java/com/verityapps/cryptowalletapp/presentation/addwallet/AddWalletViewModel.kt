package com.verityapps.cryptowalletapp.presentation.addwallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.domain.usecase.wallet.AddReadOnlyWalletUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.AddWalletResult
import com.verityapps.cryptowalletapp.domain.usecase.wallet.StartDemoAccountUseCase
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
class AddWalletViewModel @Inject constructor(
    private val addReadOnlyWallet: AddReadOnlyWalletUseCase,
    private val startDemoAccount: StartDemoAccountUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddWalletUiState())
    val uiState: StateFlow<AddWalletUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AddWalletUiEffect>(Channel.BUFFERED)
    val effects: Flow<AddWalletUiEffect> = _effects.receiveAsFlow()

    fun onEvent(event: AddWalletUiEvent) {
        when (event) {
            is AddWalletUiEvent.AddressChanged -> _uiState.update {
                it.copy(address = event.address, addressError = null, submitFailed = false)
            }
            AddWalletUiEvent.AddAddressClicked -> submit {
                when (val result = addReadOnlyWallet(_uiState.value.address)) {
                    is AddWalletResult.Added -> onWalletAdded()
                    is AddWalletResult.InvalidAddress ->
                        _uiState.update { it.copy(isSubmitting = false, addressError = result.error) }
                    is AddWalletResult.Failed -> onSubmitFailed()
                }
            }
            AddWalletUiEvent.TryDemoClicked -> submit {
                startDemoAccount().fold(
                    onSuccess = { onWalletAdded() },
                    onFailure = { onSubmitFailed() },
                )
            }
        }
    }

    private fun submit(action: suspend () -> Unit) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true, addressError = null, submitFailed = false) }
        viewModelScope.launch { action() }
    }

    private suspend fun onWalletAdded() {
        // The sheet's ViewModel outlives the sheet, so start clean for the next time it opens.
        _uiState.value = AddWalletUiState()
        _effects.send(AddWalletUiEffect.WalletAdded)
    }

    private fun onSubmitFailed() {
        _uiState.update { it.copy(isSubmitting = false, submitFailed = true) }
    }
}
