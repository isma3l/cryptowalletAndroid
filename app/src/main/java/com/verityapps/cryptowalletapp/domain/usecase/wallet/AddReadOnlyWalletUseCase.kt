package com.verityapps.cryptowalletapp.domain.usecase.wallet

import com.verityapps.cryptowalletapp.domain.model.AddressError
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import javax.inject.Inject

sealed interface AddWalletResult {
    data class Added(val wallet: Wallet) : AddWalletResult
    data class InvalidAddress(val error: AddressError) : AddWalletResult
    data class Failed(val cause: Throwable) : AddWalletResult
}

class AddReadOnlyWalletUseCase @Inject constructor(
    private val validateAddress: ValidateAddressUseCase,
    private val walletRepository: WalletRepository,
) {
    suspend operator fun invoke(rawAddress: String): AddWalletResult {
        validateAddress(rawAddress)?.let { return AddWalletResult.InvalidAddress(it) }
        return walletRepository.addReadOnlyWallet(rawAddress.trim()).fold(
            onSuccess = { AddWalletResult.Added(it) },
            onFailure = { AddWalletResult.Failed(it) },
        )
    }
}
