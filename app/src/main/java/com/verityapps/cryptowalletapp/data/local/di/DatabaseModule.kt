package com.verityapps.cryptowalletapp.data.local.di

import android.content.Context
import androidx.room.Room
import com.verityapps.cryptowalletapp.data.local.AppDatabase
import com.verityapps.cryptowalletapp.data.local.dao.FavoriteDao
import com.verityapps.cryptowalletapp.data.local.dao.MarketDao
import com.verityapps.cryptowalletapp.data.local.dao.PortfolioDao
import com.verityapps.cryptowalletapp.data.local.dao.WalletDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "coinly.db").build()

    @Provides
    fun provideMarketDao(database: AppDatabase): MarketDao = database.marketDao()

    @Provides
    fun provideWalletDao(database: AppDatabase): WalletDao = database.walletDao()

    @Provides
    fun providePortfolioDao(database: AppDatabase): PortfolioDao = database.portfolioDao()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()
}
