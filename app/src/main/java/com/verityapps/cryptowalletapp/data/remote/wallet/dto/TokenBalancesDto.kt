package com.verityapps.cryptowalletapp.data.remote.wallet.dto

import kotlinx.serialization.Serializable

/** Result of `alchemy_getTokenBalances`. Balances are hex strings in the token's smallest unit. */
@Serializable
data class TokenBalancesDto(
    val address: String,
    val tokenBalances: List<TokenBalanceDto>,
)

@Serializable
data class TokenBalanceDto(
    val contractAddress: String,
    val tokenBalance: String? = null,
)
