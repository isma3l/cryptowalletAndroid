package com.verityapps.cryptowalletapp.domain.usecase.wallet

import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import javax.inject.Inject

class StartDemoAccountUseCase @Inject constructor(
    private val walletRepository: WalletRepository,
) {
    suspend operator fun invoke(): Result<Wallet> = walletRepository.startDemoAccount()
}
