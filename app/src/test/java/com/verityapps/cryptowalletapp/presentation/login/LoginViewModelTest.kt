package com.verityapps.cryptowalletapp.presentation.login

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.usecase.auth.SignInUseCase
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val signIn: SignInUseCase = mockk()
    private val session = AuthSession(
        user = User("id", "Name", "a@b.c", AuthProvider.GOOGLE),
        idToken = "token",
    )

    @Test
    fun `initial state is idle`() {
        val viewModel = LoginViewModel(signIn)

        assertEquals(LoginUiState(), viewModel.uiState.value)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `successful sign in shows loading on the tapped button then navigates home`() = runTest {
        coEvery { signIn(AuthProvider.GOOGLE) } coAnswers {
            delay(500)
            Result.success(session)
        }
        val viewModel = LoginViewModel(signIn)

        viewModel.effects.test {
            viewModel.onEvent(LoginUiEvent.SignInClicked(AuthProvider.GOOGLE))
            assertEquals(AuthProvider.GOOGLE, viewModel.uiState.value.loadingProvider)

            assertEquals(LoginUiEffect.NavigateToHome, awaitItem())
            advanceUntilIdle()
            assertEquals(LoginUiState(), viewModel.uiState.value)
        }
    }

    @Test
    fun `failed sign in shows an error and stops loading`() = runTest {
        coEvery { signIn(any()) } returns Result.failure(IllegalStateException())
        val viewModel = LoginViewModel(signIn)

        viewModel.effects.test {
            viewModel.onEvent(LoginUiEvent.SignInClicked(AuthProvider.FACEBOOK))

            assertEquals(LoginUiEffect.ShowError(R.string.login_error), awaitItem())
            assertFalse(viewModel.uiState.value.isLoading)
        }
    }

    @Test
    fun `taps while signing in are ignored`() = runTest {
        coEvery { signIn(any()) } coAnswers {
            delay(500)
            Result.success(session)
        }
        val viewModel = LoginViewModel(signIn)

        viewModel.onEvent(LoginUiEvent.SignInClicked(AuthProvider.GOOGLE))
        viewModel.onEvent(LoginUiEvent.SignInClicked(AuthProvider.FACEBOOK))
        viewModel.onEvent(LoginUiEvent.SignInClicked(AuthProvider.GOOGLE))
        advanceUntilIdle()

        coVerify(exactly = 1) { signIn(any()) }
        coVerify(exactly = 0) { signIn(AuthProvider.FACEBOOK) }
    }
}
