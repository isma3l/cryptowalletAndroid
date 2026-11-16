package com.verityapps.cryptowalletapp.domain.usecase.wallet

import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveActiveWalletUseCase @Inject constructor(
    private val walletRepository: WalletRepository,
) {
    operator fun invoke(): Flow<Wallet?> = walletRepository.observeActiveWallet()
}
