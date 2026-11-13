package com.verityapps.cryptowalletapp.domain.usecase.auth

import com.verityapps.cryptowalletapp.domain.model.User
import com.verityapps.cryptowalletapp.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<User?> = authRepository.currentUser
}
