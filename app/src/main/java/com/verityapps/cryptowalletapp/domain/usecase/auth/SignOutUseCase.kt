package com.verityapps.cryptowalletapp.domain.usecase.auth

import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() = authRepository.signOut()
}
