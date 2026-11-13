package com.verityapps.cryptowalletapp.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.Coin

/** Decorative coin logo: the coin name is always shown or announced next to it. */
@Composable
fun CoinIcon(
    coin: Coin,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = coin.brandColor(),
    contentColor: Color = MaterialTheme.colorScheme.surface,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        when (coin) {
            Coin.BTC -> Icon(
                painter = painterResource(R.drawable.ic_currency_bitcoin),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(size * 0.6f),
            )
            Coin.ETH -> CoinGlyph(text = "Ξ", size = size, color = contentColor)
            Coin.USDC -> CoinGlyph(text = "$", size = size, color = contentColor)
        }
    }
}

@Composable
private fun CoinGlyph(text: String, size: Dp, color: Color) {
    // Sized in dp so the logo stays proportional to its circle at any font scale.
    val fontSize = with(LocalDensity.current) { (size * 0.5f).toSp() }
    Text(text = text, color = color, fontSize = fontSize, fontWeight = FontWeight.Bold)
}

@Composable
@ReadOnlyComposable
fun Coin.brandColor(): Color = when (this) {
    Coin.BTC -> CoinlyTheme.extendedColors.bitcoin
    Coin.ETH -> CoinlyTheme.extendedColors.ethereum
    Coin.USDC -> CoinlyTheme.extendedColors.usdCoin
}
