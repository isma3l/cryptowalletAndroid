package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

interface PortfolioRepository {
    /**
     * Simulated wallets are computed from their local orders. Read-only wallets emit the cached
     * balances and transfers and refresh them from the network while collected.
     */
    fun observePortfolio(wallet: Wallet): Flow<Portfolio>
}
