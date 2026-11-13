package com.verityapps.cryptowalletapp.di

import com.verityapps.cryptowalletapp.data.remote.fixture.AssetFixtureReader
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.data.remote.market.FakeMarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.market.MarketRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {

    @Binds
    abstract fun bindFixtureReader(impl: AssetFixtureReader): FixtureReader

    @Binds
    abstract fun bindMarketRemoteDataSource(impl: FakeMarketRemoteDataSource): MarketRemoteDataSource
}
