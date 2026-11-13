package com.verityapps.cryptowalletapp.data.di

import com.verityapps.cryptowalletapp.data.repository.MarketRepositoryImpl
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindMarketRepository(impl: MarketRepositoryImpl): MarketRepository
}
