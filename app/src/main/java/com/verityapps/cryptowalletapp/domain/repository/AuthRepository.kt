package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>

    suspend fun signIn(provider: AuthProvider): Result<AuthSession>

    suspend fun signOut()
}
