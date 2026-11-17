package com.verityapps.cryptowalletapp.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyDimens
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.presentation.addwallet.AddWalletSheet
import com.verityapps.cryptowalletapp.presentation.common.ChangeIndicator
import com.verityapps.cryptowalletapp.presentation.common.CoinIcon
import com.verityapps.cryptowalletapp.presentation.common.CoinlyBottomBar
import com.verityapps.cryptowalletapp.presentation.common.ObserveAsEffects
import com.verityapps.cryptowalletapp.presentation.common.SoonBadge
import com.verityapps.cryptowalletapp.presentation.common.Sparkline
import com.verityapps.cryptowalletapp.presentation.common.TopLevelDestination
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.presentation.common.UserAvatar
import com.verityapps.cryptowalletapp.presentation.common.color
import com.verityapps.cryptowalletapp.presentation.common.describe

@Composable
fun HomeScreen(
    onOpenCoin: (Coin) -> Unit,
    onTrade: (OrderSide) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveAsEffects(viewModel.effects) { effect ->
        when (effect) {
            is HomeUiEffect.ShowError ->
                snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
        }
    }

    HomeContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onOpenCoin = onOpenCoin,
        onTrade = onTrade,
        snackbarHostState = snackbarHostState,
    )

    if (uiState.isAddWalletSheetVisible) {
        AddWalletSheet(onDismiss = { viewModel.onEvent(HomeUiEvent.AddWalletDismissed) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onOpenCoin: (Coin) -> Unit,
    onTrade: (OrderSide) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    if (uiState.hasWallet) {
                        NetworkChip(modifier = Modifier.padding(end = 12.dp))
                    }
                    uiState.user?.let { user ->
                        UserAvatar(
                            initial = user.initial,
                            displayName = user.displayName,
                            modifier = Modifier.padding(end = 16.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            CoinlyBottomBar(selected = TopLevelDestination.HOME, onSelect = {})
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            val portfolio = uiState.portfolio
            when {
                portfolio != null -> portfolioItems(
                    portfolio = portfolio,
                    onOpenCoin = onOpenCoin,
                    onTrade = onTrade,
                    onWallets = { onEvent(HomeUiEvent.AddWalletClicked) },
                )
                uiState.hasWallet -> item(key = "portfolio_loading") { LoadingItem() }
                else -> emptyStateItems(uiState = uiState, onEvent = onEvent, onOpenCoin = onOpenCoin)
            }
        }
    }
}

private fun LazyListScope.portfolioItems(
    portfolio: PortfolioUi,
    onOpenCoin: (Coin) -> Unit,
    onTrade: (OrderSide) -> Unit,
    onWallets: () -> Unit,
) {
    item(key = "balance") {
        BalanceHeader(portfolio = portfolio, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    }
    item(key = "actions") {
        QuickActions(
            canTrade = portfolio.canTrade,
            onTrade = onTrade,
            onWallets = onWallets,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
    if (portfolio.assets.isNotEmpty()) {
        item(key = "assets_header") {
            SectionHeader(R.string.home_assets, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp))
        }
        item(key = "assets") {
            AssetsPager(assets = portfolio.assets, onOpenCoin = onOpenCoin)
        }
    }
    item(key = "activity_header") {
        SectionHeader(R.string.home_recent_activity, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 4.dp))
    }
    if (portfolio.activity.isEmpty()) {
        item(key = "activity_empty") {
            Text(
                text = stringResource(R.string.home_no_activity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    } else {
        items(portfolio.activity, key = { it.id }) { activity -> ActivityRow(activity = activity) }
    }
}

private fun LazyListScope.emptyStateItems(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onOpenCoin: (Coin) -> Unit,
) {
    item(key = "network") {
        NetworkSelector(modifier = Modifier.padding(horizontal = 16.dp))
    }
    item(key = "empty") {
        EmptyWalletCard(
            isStartingDemo = uiState.isStartingDemo,
            onAddWallet = { onEvent(HomeUiEvent.AddWalletClicked) },
            onTryDemo = { onEvent(HomeUiEvent.TryDemoClicked) },
            modifier = Modifier.padding(16.dp),
        )
    }
    item(key = "markets_header") {
        MarketsHeader(
            status = uiState.marketStatus,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp),
        )
    }
    if (uiState.markets.isEmpty()) {
        item(key = "markets_loading") { LoadingItem() }
    } else {
        items(uiState.markets, key = { it.coin }) { market ->
            MarketRow(market = market, onClick = { onOpenCoin(market.coin) })
        }
    }
}

@Composable
private fun LoadingItem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun NetworkSelector(modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = true,
            onClick = {},
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            label = { Text(stringResource(R.string.home_network_testnet)) },
        )
        SegmentedButton(
            selected = false,
            onClick = {},
            enabled = false,
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            label = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.home_network_mainnet))
                    Spacer(modifier = Modifier.width(8.dp))
                    SoonBadge()
                }
            },
        )
    }
}

@Composable
private fun EmptyWalletCard(
    isStartingDemo: Boolean,
    onAddWallet: () -> Unit,
    onTryDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CoinlyDimens.CardCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(CoinlyDimens.CardCornerRadius),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onAddWallet,
                enabled = !isStartingDemo,
                shape = CircleShape,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = CoinlyDimens.PillButtonHeight),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.home_add_wallet), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onTryDemo,
                enabled = !isStartingDemo,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.home_try_demo), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun MarketsHeader(status: MarketStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.home_markets),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        when (status) {
            MarketStatus.Live -> Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(CoinlyTheme.extendedColors.positive, CircleShape),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_markets_live),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            is MarketStatus.Cached -> status.lastUpdated?.let { lastUpdated ->
                Text(
                    text = stringResource(R.string.home_markets_updated, rememberShortTime(lastUpdated)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MarketStatus.Loading -> Unit
        }
    }
}

@Composable
private fun MarketRow(market: MarketItemUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(
        R.string.market_row_description,
        market.name,
        market.symbol,
        market.price,
        market.trend.describe(market.change),
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, role = Role.Button)
            .heightIn(min = 72.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoinIcon(coin = market.coin)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = market.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = market.symbol,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Sparkline(
            points = market.sparkline,
            color = if (market.trend == Trend.FLAT) MaterialTheme.colorScheme.outline else market.trend.color(),
            modifier = Modifier
                .width(56.dp)
                .height(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(96.dp)) {
            Text(
                text = market.price,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ChangeIndicator(value = market.change, trend = market.trend)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111318, heightDp = 900)
@Composable
private fun HomeContentPreview() {
    CoinlyTheme {
        HomeContent(
            uiState = HomeUiState(
                user = UserUi(initial = "K", displayName = "Karlo Demo"),
                markets = listOf(
                    MarketItemUi(Coin.BTC, "Bitcoin", "BTC", "$66,420", "2.4%", Trend.UP, listOf(1f, 2f, 1.5f, 3f, 2.8f, 4f)),
                    MarketItemUi(Coin.ETH, "Ethereum", "ETH", "$3,150", "1.1%", Trend.DOWN, listOf(4f, 3.5f, 3.8f, 2.5f, 2.7f, 1f)),
                    MarketItemUi(Coin.USDC, "USD Coin", "USDC", "$1.00", "0.0%", Trend.FLAT, listOf(1f, 1f)),
                ),
                marketStatus = MarketStatus.Live,
            ),
            onEvent = {},
            onOpenCoin = {},
            onTrade = {},
        )
    }
}
