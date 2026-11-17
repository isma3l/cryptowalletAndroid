package com.verityapps.cryptowalletapp.testutil

import com.verityapps.cryptowalletapp.data.local.dao.PortfolioDao
import com.verityapps.cryptowalletapp.data.local.entity.OnchainBalanceEntity
import com.verityapps.cryptowalletapp.data.local.entity.OnchainTransferEntity
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePortfolioDao : PortfolioDao() {
    val orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    val balances = MutableStateFlow<List<OnchainBalanceEntity>>(emptyList())
    val transfers = MutableStateFlow<List<OnchainTransferEntity>>(emptyList())

    override fun observeOrders(walletId: Long): Flow<List<OrderEntity>> =
        orders.map { all -> all.filter { it.walletId == walletId }.sortedByDescending { it.executedAtMs } }

    override suspend fun insertOrder(order: OrderEntity): Long {
        val id = (orders.value.maxOfOrNull { it.id } ?: 0L) + 1
        orders.update { it + order.copy(id = id) }
        return id
    }

    override fun observeOnchainBalances(walletId: Long): Flow<List<OnchainBalanceEntity>> =
        balances.map { all -> all.filter { it.walletId == walletId } }

    override fun observeOnchainTransfers(walletId: Long): Flow<List<OnchainTransferEntity>> =
        transfers.map { all -> all.filter { it.walletId == walletId }.sortedByDescending { it.timestampMs } }

    override suspend fun deleteOnchainBalances(walletId: Long) {
        balances.update { all -> all.filterNot { it.walletId == walletId } }
    }

    override suspend fun deleteOnchainTransfers(walletId: Long) {
        transfers.update { all -> all.filterNot { it.walletId == walletId } }
    }

    override suspend fun insertOnchainBalances(balances: List<OnchainBalanceEntity>) {
        this.balances.update { it + balances }
    }

    override suspend fun insertOnchainTransfers(transfers: List<OnchainTransferEntity>) {
        this.transfers.update { it + transfers }
    }
}
