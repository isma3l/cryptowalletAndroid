package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.core.common.result.suspendRunCatching
import com.verityapps.cryptowalletapp.data.local.dao.PortfolioDao
import com.verityapps.cryptowalletapp.data.mapper.onchainBalanceEntity
import com.verityapps.cryptowalletapp.data.mapper.toActivity
import com.verityapps.cryptowalletapp.data.mapper.toDomain
import com.verityapps.cryptowalletapp.data.mapper.toEntity
import com.verityapps.cryptowalletapp.data.remote.wallet.SEPOLIA_USDC_CONTRACT
import com.verityapps.cryptowalletapp.data.remote.wallet.WalletRemoteDataSource
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.SimulatedLedger
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Singleton
class PortfolioRepositoryImpl @Inject constructor(
    private val portfolioDao: PortfolioDao,
    private val remote: WalletRemoteDataSource,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PortfolioRepository {

    private enum class RefreshState { IN_PROGRESS, SUCCEEDED, FAILED }

    override fun observePortfolio(wallet: Wallet): Flow<Portfolio> = when (wallet.type) {
        WalletType.DEMO -> observeSimulated(wallet)
        WalletType.READ_ONLY -> observeOnchain(wallet)
    }.flowOn(ioDispatcher)

    private fun observeSimulated(wallet: Wallet): Flow<Portfolio> =
        portfolioDao.observeOrders(wallet.id).map { entities ->
            val orders = entities.map { it.toDomain() }
            val balances = SimulatedLedger.balances(wallet.startingCashUsd ?: BigDecimal.ZERO, orders)
            Portfolio(
                wallet = wallet,
                cashUsd = balances.cashUsd,
                holdings = balances.holdings,
                costBasisUsd = balances.costBasisUsd,
                activity = orders.map { it.toActivity() },
                cachedAt = null,
            )
        }

    private fun observeOnchain(wallet: Wallet): Flow<Portfolio> = channelFlow {
        val refreshState = MutableStateFlow(RefreshState.IN_PROGRESS)
        launch {
            val refreshed = refreshOnchain(wallet)
            refreshState.value = if (refreshed) RefreshState.SUCCEEDED else RefreshState.FAILED
        }
        combine(
            portfolioDao.observeOnchainBalances(wallet.id),
            portfolioDao.observeOnchainTransfers(wallet.id),
            refreshState,
        ) { balances, transfers, state ->
            // Without a cache, wait for the first refresh instead of flashing an empty wallet.
            if (balances.isEmpty() && state == RefreshState.IN_PROGRESS) return@combine null
            Portfolio(
                wallet = wallet,
                cashUsd = null,
                holdings = balances.associate { Coin.valueOf(it.coin) to it.amount },
                costBasisUsd = emptyMap(),
                activity = transfers.map { it.toActivity() },
                cachedAt = if (state == RefreshState.FAILED) {
                    balances.maxOfOrNull { it.updatedAtMs }?.let(Instant::ofEpochMilli)
                } else {
                    null
                },
            )
        }
            .filterNotNull()
            .collect { send(it) }
    }

    private suspend fun refreshOnchain(wallet: Wallet): Boolean = suspendRunCatching {
        val address = requireNotNull(wallet.address) { "Read-only wallet without address" }
        val now = clock.millis()
        val ethBalance = remote.getBalance(address)
        val tokenBalances = remote.getTokenBalances(address, listOf(SEPOLIA_USDC_CONTRACT))
        val usdcBalance = tokenBalances.tokenBalances
            .firstOrNull { it.contractAddress.equals(SEPOLIA_USDC_CONTRACT, ignoreCase = true) }
            ?.tokenBalance ?: "0x0"
        val transfers = remote.getAssetTransfers(fromAddress = address, toAddress = null).transfers +
            remote.getAssetTransfers(fromAddress = null, toAddress = address).transfers

        portfolioDao.replaceOnchainData(
            walletId = wallet.id,
            balances = listOf(
                onchainBalanceEntity(wallet.id, Coin.ETH, ethBalance, now),
                onchainBalanceEntity(wallet.id, Coin.USDC, usdcBalance, now),
            ),
            transfers = transfers
                .distinctBy { it.uniqueId }
                .mapNotNull { it.toEntity(wallet.id, address) },
        )
    }.isSuccess
}
