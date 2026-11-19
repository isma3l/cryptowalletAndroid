package com.verityapps.cryptowalletapp.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.verityapps.cryptowalletapp.presentation.coindetail.CoinDetailScreen
import com.verityapps.cryptowalletapp.presentation.home.HomeScreen
import com.verityapps.cryptowalletapp.presentation.login.LoginScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = LoginRoute,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        composable<LoginRoute> {
            LoginScreen(
                onSignedIn = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onOpenCoin = { coin -> navController.navigate(CoinDetailRoute(coin.name)) },
                onTrade = {},
            )
        }
        composable<CoinDetailRoute> {
            CoinDetailScreen(
                onBack = { navController.popBackStack() },
                onTrade = {},
            )
        }
    }
}
