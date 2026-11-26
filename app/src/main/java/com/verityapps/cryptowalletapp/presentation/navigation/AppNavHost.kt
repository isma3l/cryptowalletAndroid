package com.verityapps.cryptowalletapp.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.verityapps.cryptowalletapp.presentation.coindetail.CoinDetailScreen
import com.verityapps.cryptowalletapp.presentation.home.HomeScreen
import com.verityapps.cryptowalletapp.presentation.login.LoginScreen
import com.verityapps.cryptowalletapp.presentation.trade.TradeScreen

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
                onTrade = { side -> navController.navigate(TradeRoute(side = side.name)) },
            )
        }
        composable<CoinDetailRoute> { entry ->
            val coin = entry.toRoute<CoinDetailRoute>().coin
            CoinDetailScreen(
                onBack = { navController.popBackStack() },
                onTrade = { side -> navController.navigate(TradeRoute(side = side.name, coin = coin)) },
            )
        }
        composable<TradeRoute> {
            TradeScreen(onClose = { navController.popBackStack() })
        }
    }
}
