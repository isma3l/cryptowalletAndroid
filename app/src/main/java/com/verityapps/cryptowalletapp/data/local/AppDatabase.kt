package com.verityapps.cryptowalletapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.verityapps.cryptowalletapp.data.local.dao.FavoriteDao
import com.verityapps.cryptowalletapp.data.local.dao.MarketDao
import com.verityapps.cryptowalletapp.data.local.dao.PortfolioDao
import com.verityapps.cryptowalletapp.data.local.dao.WalletDao
import com.verityapps.cryptowalletapp.data.local.entity.FavoriteEntity
import com.verityapps.cryptowalletapp.data.local.entity.OnchainBalanceEntity
import com.verityapps.cryptowalletapp.data.local.entity.OnchainTransferEntity
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.local.entity.PriceEntity
import com.verityapps.cryptowalletapp.data.local.entity.PricePointEntity
import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity

@Database(
    entities = [
        PriceEntity::class,
        PricePointEntity::class,
        WalletEntity::class,
        OrderEntity::class,
        OnchainBalanceEntity::class,
        OnchainTransferEntity::class,
        FavoriteEntity::class,
    ],
    version = 1,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketDao(): MarketDao

    abstract fun walletDao(): WalletDao

    abstract fun portfolioDao(): PortfolioDao

    abstract fun favoriteDao(): FavoriteDao
}
