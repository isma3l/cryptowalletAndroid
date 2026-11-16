package com.verityapps.cryptowalletapp.domain.model

import java.math.BigDecimal
import java.time.Instant

enum class WalletType {
    /** A public address added by the user. Balances are read from the network; no trading. */
    READ_ONLY,

    /** The simulated account: starts with cash and trades with simulated orders. */
    DEMO,
}

data class Wallet(
    val id: Long,
    val type: WalletType,
    val address: String?,
    val startingCashUsd: BigDecimal?,
    val createdAt: Instant,
) {
    val canTrade: Boolean get() = type == WalletType.DEMO
}
