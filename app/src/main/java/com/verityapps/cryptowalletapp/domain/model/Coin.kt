package com.verityapps.cryptowalletapp.domain.model

enum class Coin(
    val symbol: String,
    val displayName: String,
    val decimals: Int,
) {
    BTC(symbol = "BTC", displayName = "Bitcoin", decimals = 8),
    ETH(symbol = "ETH", displayName = "Ethereum", decimals = 18),
    USDC(symbol = "USDC", displayName = "USD Coin", decimals = 6),
}
