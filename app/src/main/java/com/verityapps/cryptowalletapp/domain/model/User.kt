package com.verityapps.cryptowalletapp.domain.model

enum class AuthProvider { GOOGLE, FACEBOOK }

data class User(
    val id: String,
    val displayName: String,
    val email: String,
    val provider: AuthProvider,
)

data class AuthSession(
    val user: User,
    val idToken: String,
)
