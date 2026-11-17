package com.verityapps.cryptowalletapp.di

import com.verityapps.cryptowalletapp.data.remote.demo.DemoAccountDataSource
import com.verityapps.cryptowalletapp.data.remote.demo.SepoliaDemoAccountDataSource
import com.verityapps.cryptowalletapp.data.remote.market.BinanceMarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.market.MarketRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.wallet.AlchemyWalletRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.wallet.WalletRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {

    @Binds
    abstract fun bindMarketRemoteDataSource(impl: BinanceMarketRemoteDataSource): MarketRemoteDataSource

    @Binds
    abstract fun bindDemoAccountDataSource(impl: SepoliaDemoAccountDataSource): DemoAccountDataSource

    @Binds
    abstract fun bindWalletRemoteDataSource(impl: AlchemyWalletRemoteDataSource): WalletRemoteDataSource
}
