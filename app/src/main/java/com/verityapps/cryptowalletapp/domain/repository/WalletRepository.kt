package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    /** The wallet Home shows: the one added or selected most recently, or null if none. */
    fun observeActiveWallet(): Flow<Wallet?>

    /** Adds the address, or reactivates it if it was already added. */
    suspend fun addReadOnlyWallet(address: String): Result<Wallet>

    /** Creates and seeds the simulated account the first time; reactivates it afterwards. */
    suspend fun startDemoAccount(): Result<Wallet>
}
