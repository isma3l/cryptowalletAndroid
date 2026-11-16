package com.verityapps.cryptowalletapp.testutil

import com.verityapps.cryptowalletapp.data.local.dao.WalletDao
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeWalletDao : WalletDao() {
    val wallets = MutableStateFlow<List<WalletEntity>>(emptyList())
    val orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    private var nextWalletId = 1L
    private var nextOrderId = 1L

    override fun observeActiveWallet(): Flow<WalletEntity?> =
        wallets.map { all -> all.sortedWith(compareByDescending<WalletEntity> { it.activatedAtMs }.thenByDescending { it.id }).firstOrNull() }

    override suspend fun findByAddress(address: String): WalletEntity? =
        wallets.value.firstOrNull { it.address.equals(address, ignoreCase = true) }

    override suspend fun findByType(type: String): WalletEntity? = wallets.value.firstOrNull { it.type == type }

    override suspend fun insertWallet(wallet: WalletEntity): Long {
        val id = nextWalletId++
        wallets.update { it + wallet.copy(id = id) }
        return id
    }

    override suspend fun activate(id: Long, activatedAtMs: Long) {
        wallets.update { all -> all.map { if (it.id == id) it.copy(activatedAtMs = activatedAtMs) else it } }
    }

    override suspend fun insertOrders(orders: List<OrderEntity>) {
        this.orders.update { current -> current + orders.map { it.copy(id = nextOrderId++) } }
    }
}
