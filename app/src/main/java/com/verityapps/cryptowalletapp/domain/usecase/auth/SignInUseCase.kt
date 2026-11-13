package com.verityapps.cryptowalletapp.domain.usecase.auth

import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.AuthSession
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(provider: AuthProvider): Result<AuthSession> =
        authRepository.signIn(provider)
}
