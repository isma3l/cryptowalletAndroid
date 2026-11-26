package com.verityapps.cryptowalletapp.data.di

import com.verityapps.cryptowalletapp.data.repository.FavoritesRepositoryImpl
import com.verityapps.cryptowalletapp.data.repository.MarketRepositoryImpl
import com.verityapps.cryptowalletapp.data.repository.OrderRepositoryImpl
import com.verityapps.cryptowalletapp.data.repository.PortfolioRepositoryImpl
import com.verityapps.cryptowalletapp.data.repository.WalletRepositoryImpl
import com.verityapps.cryptowalletapp.domain.repository.FavoritesRepository
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.OrderRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindMarketRepository(impl: MarketRepositoryImpl): MarketRepository

    @Binds
    abstract fun bindWalletRepository(impl: WalletRepositoryImpl): WalletRepository

    @Binds
    abstract fun bindPortfolioRepository(impl: PortfolioRepositoryImpl): PortfolioRepository

    @Binds
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}
