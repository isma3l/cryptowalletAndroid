package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class FirebaseAuthRepository @Inject constructor() : AuthRepository {

    override val currentUser: Flow<User?>
        get() = TODO("not implemented yet")

    override suspend fun signIn(provider: AuthProvider): Result<AuthSession> =
        TODO("not implemented yet")

    override suspend fun signOut(): Unit = TODO("not implemented yet")
}
