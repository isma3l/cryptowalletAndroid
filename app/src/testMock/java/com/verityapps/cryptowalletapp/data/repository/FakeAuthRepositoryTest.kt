package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeAuthRepositoryTest {

    private val repository = FakeAuthRepository()

    @Test
    fun `sign in returns the demo user for the chosen provider after a short delay`() = runTest {
        val session = repository.signIn(AuthProvider.FACEBOOK).getOrThrow()

        assertEquals(FakeAuthRepository.SIGN_IN_DELAY_MS, currentTime)
        assertEquals("demo-user-1", session.user.id)
        assertEquals("Karlo Demo", session.user.displayName)
        assertEquals("demo@coinly.dev", session.user.email)
        assertEquals(AuthProvider.FACEBOOK, session.user.provider)
        assertEquals("fake-id-token-123", session.idToken)
    }

    @Test
    fun `current user follows sign in and sign out`() = runTest {
        repository.currentUser.test {
            assertNull(awaitItem())

            repository.signIn(AuthProvider.GOOGLE)
            assertEquals(AuthProvider.GOOGLE, awaitItem()?.provider)

            repository.signOut()
            assertNull(awaitItem())
        }
    }
}
