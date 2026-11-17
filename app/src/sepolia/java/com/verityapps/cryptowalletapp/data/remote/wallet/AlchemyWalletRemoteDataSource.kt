package com.verityapps.cryptowalletapp.data.remote.wallet

import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransfersDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TokenBalancesDto
import javax.inject.Inject

class AlchemyWalletRemoteDataSource @Inject constructor() : WalletRemoteDataSource {

    override suspend fun getBalance(address: String): String = TODO("not implemented yet")

    override suspend fun getTokenBalances(address: String, contractAddresses: List<String>): TokenBalancesDto =
        TODO("not implemented yet")

    override suspend fun getAssetTransfers(fromAddress: String?, toAddress: String?): AssetTransfersDto =
        TODO("not implemented yet")
}
