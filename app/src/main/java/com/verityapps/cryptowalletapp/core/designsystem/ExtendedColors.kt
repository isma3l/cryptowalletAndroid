package com.verityapps.cryptowalletapp.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic colors that Material 3 has no slot for: gains/losses and coin brand colors. */
@Immutable
data class ExtendedColors(
    val positive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val onNegativeContainer: Color,
    val bitcoin: Color,
    val ethereum: Color,
    val usdCoin: Color,
    val googleBadge: Color,
    val onGoogleBadge: Color,
    val facebookBadge: Color,
    val onFacebookBadge: Color,
)

internal val CoinlyExtendedColors = ExtendedColors(
    positive = Positive,
    positiveContainer = PositiveContainer,
    onPositiveContainer = OnPositiveContainer,
    negative = Negative,
    negativeContainer = NegativeContainer,
    onNegativeContainer = OnNegativeContainer,
    bitcoin = Bitcoin,
    ethereum = Ethereum,
    usdCoin = UsdCoin,
    googleBadge = GoogleBadge,
    onGoogleBadge = OnGoogleBadge,
    facebookBadge = FacebookBadge,
    onFacebookBadge = OnFacebookBadge,
)

internal val LocalExtendedColors = staticCompositionLocalOf { CoinlyExtendedColors }
