package com.verityapps.cryptowalletapp.di

import com.verityapps.cryptowalletapp.data.remote.demo.DemoAccountDataSource
import com.verityapps.cryptowalletapp.data.remote.demo.FakeDemoAccountDataSource
import com.verityapps.cryptowalletapp.data.remote.fixture.AssetFixtureReader
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.data.remote.market.FakeMarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.market.MarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.wallet.FakeWalletRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.wallet.WalletRemoteDataSource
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

    @Binds
    abstract fun bindDemoAccountDataSource(impl: FakeDemoAccountDataSource): DemoAccountDataSource

    @Binds
    abstract fun bindWalletRemoteDataSource(impl: FakeWalletRemoteDataSource): WalletRemoteDataSource
}
