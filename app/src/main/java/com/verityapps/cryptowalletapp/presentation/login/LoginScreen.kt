package com.verityapps.cryptowalletapp.presentation.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyDimens
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.AuthProvider
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.presentation.common.CoinIcon
import com.verityapps.cryptowalletapp.presentation.common.ObserveAsEffects

@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveAsEffects(viewModel.effects) { effect ->
        when (effect) {
            LoginUiEffect.NavigateToHome -> onSignedIn()
            is LoginUiEffect.ShowError ->
                snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
        }
    }

    LoginContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Fills the screen when there is room and scrolls at large font scales.
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Branding()
                SignInActions(uiState = uiState, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun Branding() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CoinsIllustration()
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(320.dp),
        )
    }
}

@Composable
private fun CoinsIllustration() {
    val background = MaterialTheme.colorScheme.background
    val sideCoinContainer = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(102.dp)
            .clearAndSetSemantics {},
    ) {
        CoinIcon(
            coin = Coin.ETH,
            size = 70.dp,
            containerColor = sideCoinContainer,
            contentColor = CoinlyTheme.extendedColors.ethereum,
            modifier = Modifier.align(Alignment.BottomStart),
        )
        CoinIcon(
            coin = Coin.USDC,
            size = 70.dp,
            containerColor = sideCoinContainer,
            contentColor = CoinlyTheme.extendedColors.usdCoin,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .border(BorderStroke(4.dp, background), CircleShape)
                .padding(4.dp),
        ) {
            CoinIcon(coin = Coin.BTC, size = 88.dp, contentColor = background)
        }
    }
}

@Composable
private fun SignInActions(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val googleLoading = uiState.loadingProvider == AuthProvider.GOOGLE
        val facebookLoading = uiState.loadingProvider == AuthProvider.FACEBOOK
        val signingIn = stringResource(R.string.login_signing_in)

        Button(
            onClick = { onEvent(LoginUiEvent.SignInClicked(AuthProvider.GOOGLE)) },
            enabled = !uiState.isLoading || googleLoading,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CoinlyDimens.PillButtonHeight)
                .semantics { if (googleLoading) stateDescription = signingIn },
        ) {
            ProviderButtonContent(
                label = stringResource(R.string.login_continue_google),
                loading = googleLoading,
                badgeText = "G",
                badgeColor = CoinlyTheme.extendedColors.googleBadge,
                onBadgeColor = CoinlyTheme.extendedColors.onGoogleBadge,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { onEvent(LoginUiEvent.SignInClicked(AuthProvider.FACEBOOK)) },
            enabled = !uiState.isLoading || facebookLoading,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CoinlyDimens.PillButtonHeight)
                .semantics { if (facebookLoading) stateDescription = signingIn },
        ) {
            ProviderButtonContent(
                label = stringResource(R.string.login_continue_facebook),
                loading = facebookLoading,
                badgeText = "f",
                badgeColor = CoinlyTheme.extendedColors.facebookBadge,
                onBadgeColor = CoinlyTheme.extendedColors.onFacebookBadge,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.login_terms),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProviderButtonContent(
    label: String,
    loading: Boolean,
    badgeText: String,
    badgeColor: Color,
    onBadgeColor: Color,
) {
    if (loading) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = LocalContentColor.current,
            strokeWidth = 2.dp,
        )
    } else {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(badgeColor, CircleShape)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = badgeText,
                color = onBadgeColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(text = label, style = MaterialTheme.typography.titleMedium)
}

@Preview(showBackground = true, backgroundColor = 0xFF111318)
@Composable
private fun LoginContentPreview() {
    CoinlyTheme {
        LoginContent(uiState = LoginUiState(), onEvent = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111318)
@Composable
private fun LoginContentLoadingPreview() {
    CoinlyTheme {
        LoginContent(uiState = LoginUiState(loadingProvider = AuthProvider.GOOGLE), onEvent = {})
    }
}
