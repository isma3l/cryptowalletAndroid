package com.verityapps.cryptowalletapp.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.verityapps.cryptowalletapp.feature.auth.presentation.navigation.authGraph

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AuthGraph
    ) {
        authGraph()
    }
}