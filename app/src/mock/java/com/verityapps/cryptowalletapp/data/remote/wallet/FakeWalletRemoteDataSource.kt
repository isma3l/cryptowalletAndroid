package com.verityapps.cryptowalletapp.data.remote.wallet

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.data.remote.rpc.JsonRpcResponse
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransfersDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TokenBalancesDto
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Serves the same JSON-RPC fixtures for any address. The fixtures use an `{{address}}`
 * placeholder so transfers point to and from whichever address was added.
 */
class FakeWalletRemoteDataSource @Inject constructor(
    private val fixtures: FixtureReader,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : WalletRemoteDataSource {

    override suspend fun getBalance(address: String): String =
        rpcResult<String>("eth_getBalance.json", address)

    override suspend fun getTokenBalances(address: String, contractAddresses: List<String>): TokenBalancesDto {
        val all = rpcResult<TokenBalancesDto>("alchemy_getTokenBalances.json", address)
        return all.copy(
            tokenBalances = all.tokenBalances.filter { balance ->
                contractAddresses.any { it.equals(balance.contractAddress, ignoreCase = true) }
            },
        )
    }

    override suspend fun getAssetTransfers(fromAddress: String?, toAddress: String?): AssetTransfersDto {
        val address = fromAddress ?: toAddress ?: return AssetTransfersDto(emptyList())
        val all = rpcResult<AssetTransfersDto>("alchemy_getAssetTransfers.json", address)
        return all.copy(
            transfers = all.transfers.filter { transfer ->
                (fromAddress == null || transfer.from.equals(fromAddress, ignoreCase = true)) &&
                    (toAddress == null || transfer.to.equals(toAddress, ignoreCase = true))
            },
        )
    }

    private suspend inline fun <reified T> rpcResult(fileName: String, address: String): T =
        withContext(ioDispatcher) {
            val raw = fixtures.read(fileName).replace(ADDRESS_PLACEHOLDER, address)
            json.decodeFromString<JsonRpcResponse<T>>(raw).resultOrThrow()
        }

    private companion object {
        const val ADDRESS_PLACEHOLDER = "{{address}}"
    }
}
