package com.verityapps.cryptowalletapp.feature.auth.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.verityapps.cryptowalletapp.core.navigation.AuthGraph
import com.verityapps.cryptowalletapp.core.navigation.LoginRoute
import com.verityapps.cryptowalletapp.feature.auth.presentation.LoginScreen

fun NavGraphBuilder.authGraph() {
    navigation<AuthGraph>(
        startDestination = LoginRoute
    ) {
        composable<LoginRoute> {
            LoginScreen()
        }
    }
}