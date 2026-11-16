package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.core.common.result.suspendRunCatching
import com.verityapps.cryptowalletapp.data.local.dao.WalletDao
import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity
import com.verityapps.cryptowalletapp.data.mapper.toDomain
import com.verityapps.cryptowalletapp.data.mapper.toEntity
import com.verityapps.cryptowalletapp.data.remote.demo.DemoAccountDataSource
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import java.math.BigDecimal
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class WalletRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao,
    private val demoAccountDataSource: DemoAccountDataSource,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : WalletRepository {

    override fun observeActiveWallet(): Flow<Wallet?> =
        walletDao.observeActiveWallet()
            .map { it?.toDomain() }
            .flowOn(ioDispatcher)

    override suspend fun addReadOnlyWallet(address: String): Result<Wallet> = suspendRunCatching {
        withContext(ioDispatcher) {
            val now = clock.millis()
            val existing = walletDao.findByAddress(address)
            if (existing != null) {
                walletDao.activate(existing.id, now)
                existing.copy(activatedAtMs = now).toDomain()
            } else {
                val wallet = WalletEntity(
                    type = WalletType.READ_ONLY.name,
                    address = address,
                    startingCashUsd = null,
                    createdAtMs = now,
                    activatedAtMs = now,
                )
                wallet.copy(id = walletDao.insertWallet(wallet)).toDomain()
            }
        }
    }

    override suspend fun startDemoAccount(): Result<Wallet> = suspendRunCatching {
        withContext(ioDispatcher) {
            val now = clock.millis()
            val existing = walletDao.findByType(WalletType.DEMO.name)
            if (existing != null) {
                walletDao.activate(existing.id, now)
                return@withContext existing.copy(activatedAtMs = now).toDomain()
            }
            val seed = demoAccountDataSource.getDemoAccount()
            val wallet = WalletEntity(
                type = WalletType.DEMO.name,
                address = null,
                startingCashUsd = BigDecimal(seed.startingCashUsd),
                createdAtMs = now,
                activatedAtMs = now,
            )
            val orders = seed.orders.map { it.toEntity(walletId = 0, nowMs = now) }
            wallet.copy(id = walletDao.insertWalletWithOrders(wallet, orders)).toDomain()
        }
    }
}
