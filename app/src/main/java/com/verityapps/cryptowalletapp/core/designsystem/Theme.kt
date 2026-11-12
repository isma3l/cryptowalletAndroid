package com.verityapps.cryptowalletapp.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CryptoGreen,
    onPrimary = DarkBackground,
    primaryContainer = CryptoGreenDark,
    onPrimaryContainer = DarkOnBackground,

    secondary = CryptoBlue,
    onSecondary = DarkBackground,
    secondaryContainer = CryptoBlueDark,
    onSecondaryContainer = DarkOnBackground,

    background = DarkBackground,
    onBackground = DarkOnBackground,

    surface = DarkSurface,
    onSurface = DarkOnSurface,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,

    outline = DarkOutline,

    error = NegativeRed,
    onError = DarkBackground,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = CryptoGreenDark,
    onPrimary = LightSurface,
    primaryContainer = CryptoGreenLight,
    onPrimaryContainer = LightOnBackground,

    secondary = CryptoBlueDark,
    onSecondary = LightSurface,
    secondaryContainer = CryptoBlueLight,
    onSecondaryContainer = LightOnBackground,

    background = LightBackground,
    onBackground = LightOnBackground,

    surface = LightSurface,
    onSurface = LightOnSurface,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,

    outline = LightOutline,

    error = NegativeRed,
    onError = LightSurface,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

@Composable
fun CryptoWalletTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        },
        typography = CryptoWalletTypography,
        shapes = CryptoWalletShapes,
        content = content
    )
}