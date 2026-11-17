package com.verityapps.cryptowalletapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.verityapps.cryptowalletapp.data.local.entity.OnchainBalanceEntity
import com.verityapps.cryptowalletapp.data.local.entity.OnchainTransferEntity
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PortfolioDao {

    @Query("SELECT * FROM orders WHERE walletId = :walletId ORDER BY executedAtMs DESC, id DESC")
    abstract fun observeOrders(walletId: Long): Flow<List<OrderEntity>>

    @Insert
    abstract suspend fun insertOrder(order: OrderEntity): Long

    @Query("SELECT * FROM onchain_balances WHERE walletId = :walletId")
    abstract fun observeOnchainBalances(walletId: Long): Flow<List<OnchainBalanceEntity>>

    @Query("SELECT * FROM onchain_transfers WHERE walletId = :walletId ORDER BY timestampMs DESC")
    abstract fun observeOnchainTransfers(walletId: Long): Flow<List<OnchainTransferEntity>>

    @Query("DELETE FROM onchain_balances WHERE walletId = :walletId")
    protected abstract suspend fun deleteOnchainBalances(walletId: Long)

    @Query("DELETE FROM onchain_transfers WHERE walletId = :walletId")
    protected abstract suspend fun deleteOnchainTransfers(walletId: Long)

    @Insert
    protected abstract suspend fun insertOnchainBalances(balances: List<OnchainBalanceEntity>)

    @Insert
    protected abstract suspend fun insertOnchainTransfers(transfers: List<OnchainTransferEntity>)

    /** Swaps the cached snapshot in one transaction so observers never see a half-written wallet. */
    @Transaction
    open suspend fun replaceOnchainData(
        walletId: Long,
        balances: List<OnchainBalanceEntity>,
        transfers: List<OnchainTransferEntity>,
    ) {
        deleteOnchainBalances(walletId)
        deleteOnchainTransfers(walletId)
        insertOnchainBalances(balances)
        insertOnchainTransfers(transfers)
    }
}
