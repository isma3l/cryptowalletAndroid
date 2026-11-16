package com.verityapps.cryptowalletapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class WalletDao {

    @Query("SELECT * FROM wallets ORDER BY activatedAtMs DESC, id DESC LIMIT 1")
    abstract fun observeActiveWallet(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE address = :address COLLATE NOCASE LIMIT 1")
    abstract suspend fun findByAddress(address: String): WalletEntity?

    @Query("SELECT * FROM wallets WHERE type = :type LIMIT 1")
    abstract suspend fun findByType(type: String): WalletEntity?

    @Insert
    abstract suspend fun insertWallet(wallet: WalletEntity): Long

    @Query("UPDATE wallets SET activatedAtMs = :activatedAtMs WHERE id = :id")
    abstract suspend fun activate(id: Long, activatedAtMs: Long)

    @Insert
    protected abstract suspend fun insertOrders(orders: List<OrderEntity>)

    /** Inserts the wallet and its seed orders atomically; returns the new wallet id. */
    @Transaction
    open suspend fun insertWalletWithOrders(wallet: WalletEntity, orders: List<OrderEntity>): Long {
        val walletId = insertWallet(wallet)
        insertOrders(orders.map { it.copy(walletId = walletId) })
        return walletId
    }
}
