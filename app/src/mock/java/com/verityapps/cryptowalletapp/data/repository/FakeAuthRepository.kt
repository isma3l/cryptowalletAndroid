package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Signs in a hardcoded demo user after a short delay. The session lives in memory only. */
@Singleton
class FakeAuthRepository @Inject constructor() : AuthRepository {

    private val session = MutableStateFlow<AuthSession?>(null)

    override val currentUser = session.map { it?.user }

    override suspend fun signIn(provider: AuthProvider): Result<AuthSession> {
        delay(SIGN_IN_DELAY_MS)
        val newSession = AuthSession(
            user = User(
                id = "demo-user-1",
                displayName = "Karlo Demo",
                email = "demo@coinly.dev",
                provider = provider,
            ),
            idToken = "fake-id-token-123",
        )
        session.value = newSession
        return Result.success(newSession)
    }

    override suspend fun signOut() {
        session.value = null
    }

    companion object {
        const val SIGN_IN_DELAY_MS = 500L
    }
}
