package com.verityapps.cryptowalletapp.data.remote.wallet

import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransfersDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TokenBalancesDto

/** Read-only chain data for a public address, shaped after the Alchemy JSON-RPC API. */
interface WalletRemoteDataSource {
    /** `eth_getBalance`: native balance in wei, as a hex string. */
    suspend fun getBalance(address: String): String

    /** `alchemy_getTokenBalances` for the given token contracts. */
    suspend fun getTokenBalances(address: String, contractAddresses: List<String>): TokenBalancesDto

    /** `alchemy_getAssetTransfers`, filtered by sender or recipient. */
    suspend fun getAssetTransfers(fromAddress: String?, toAddress: String?): AssetTransfersDto
}
