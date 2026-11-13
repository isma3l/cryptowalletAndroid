package com.verityapps.cryptowalletapp.di

import com.verityapps.cryptowalletapp.data.repository.FirebaseAuthRepository
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository
}
