package com.verityapps.cryptowalletapp.domain.usecase.auth

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {

    private val repository: AuthRepository = mockk()
    private val user = User("id", "Name", "a@b.c", AuthProvider.GOOGLE)

    @Test
    fun `sign in delegates to the repository with the chosen provider`() = runTest {
        val session = AuthSession(user.copy(provider = AuthProvider.FACEBOOK), "token")
        coEvery { repository.signIn(AuthProvider.FACEBOOK) } returns Result.success(session)

        val result = SignInUseCase(repository)(AuthProvider.FACEBOOK)

        assertEquals(session, result.getOrNull())
        coVerify(exactly = 1) { repository.signIn(AuthProvider.FACEBOOK) }
    }

    @Test
    fun `sign in propagates repository failures`() = runTest {
        val error = IllegalStateException("boom")
        coEvery { repository.signIn(any()) } returns Result.failure(error)

        val result = SignInUseCase(repository)(AuthProvider.GOOGLE)

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }

    @Test
    fun `observe current user emits repository values`() = runTest {
        every { repository.currentUser } returns flowOf(null, user)

        ObserveCurrentUserUseCase(repository)().test {
            assertEquals(null, awaitItem())
            assertEquals(user, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `sign out delegates to the repository`() = runTest {
        coEvery { repository.signOut() } just runs

        SignOutUseCase(repository)()

        coVerify(exactly = 1) { repository.signOut() }
    }
}
