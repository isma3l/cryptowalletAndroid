package com.verityapps.cryptowalletapp.presentation.trade

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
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
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.presentation.common.CoinIcon
import com.verityapps.cryptowalletapp.presentation.common.ObserveAsEffects

@Composable
fun TradeScreen(
    onClose: () -> Unit,
    viewModel: TradeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveAsEffects(viewModel.effects) { effect ->
        when (effect) {
            TradeUiEffect.OrderPlaced -> onClose()
            TradeUiEffect.ShowFailure -> snackbarHostState.showSnackbar(resources.getString(R.string.trade_failed))
        }
    }

    TradeContent(uiState = uiState, onEvent = viewModel::onEvent, onClose = onClose, snackbarHostState = snackbarHostState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeContent(
    uiState: TradeUiState,
    onEvent: (TradeUiEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.common_close))
                    }
                },
                title = { Text(stringResource(R.string.trade_title)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SideSelector(selected = uiState.side, onSelect = { onEvent(TradeUiEvent.SideSelected(it)) })
            Spacer(modifier = Modifier.height(24.dp))
            AmountSection(uiState = uiState, onToggleUnit = { onEvent(TradeUiEvent.UnitToggled) })
            Spacer(modifier = Modifier.height(16.dp))
            CoinSelector(
                coin = uiState.coin,
                side = uiState.side,
                available = uiState.available,
                onSelect = { onEvent(TradeUiEvent.CoinSelected(it)) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            FractionShortcuts(enabled = uiState.isTradable, onSelect = { onEvent(TradeUiEvent.FractionSelected(it)) })
            Spacer(modifier = Modifier.height(12.dp))
            PriceAndFee(uiState = uiState)
            Keypad(
                onKey = { onEvent(TradeUiEvent.KeyPressed(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            ConfirmButton(uiState = uiState, onConfirm = { onEvent(TradeUiEvent.ConfirmClicked) })
        }
    }
}

@Composable
private fun SideSelector(selected: OrderSide, onSelect: (OrderSide) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        OrderSide.entries.forEachIndexed { index, side ->
            SegmentedButton(
                selected = side == selected,
                onClick = { onSelect(side) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = OrderSide.entries.size),
                label = { Text(stringResource(side.label())) },
            )
        }
    }
}

@Composable
private fun AmountSection(uiState: TradeUiState, onToggleUnit: () -> Unit) {
    val label = when (uiState.side to uiState.inputUnit) {
        OrderSide.BUY to InputUnit.USD -> R.string.trade_you_pay
        OrderSide.SELL to InputUnit.USD -> R.string.trade_you_receive
        OrderSide.BUY to InputUnit.COIN -> R.string.trade_you_buy
        else -> R.string.trade_you_sell
    }
    Text(
        text = stringResource(label),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = uiState.amount,
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    Spacer(modifier = Modifier.height(8.dp))
    val error = uiState.error
    if (error != null) {
        Text(
            text = stringResource(error.messageRes(), uiState.available.orEmpty()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .heightIn(min = 40.dp)
                .semantics { liveRegion = LiveRegionMode.Assertive },
        )
    } else {
        val switchDescription = stringResource(
            R.string.trade_switch_unit,
            if (uiState.inputUnit == InputUnit.USD) uiState.coin.symbol else stringResource(R.string.trade_usd),
        )
        Surface(
            onClick = onToggleUnit,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .heightIn(min = 40.dp)
                .semantics { contentDescription = "≈ ${uiState.equivalent.orEmpty()}. $switchDescription" },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "≈ ${uiState.equivalent ?: "—"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_swap_vert),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun CoinSelector(
    coin: Coin,
    side: OrderSide,
    available: String?,
    onSelect: (Coin) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val availableText = available?.let {
        stringResource(if (side == OrderSide.BUY) R.string.trade_cash_available else R.string.trade_coin_available, it)
    }
    val description = stringResource(R.string.trade_choose_coin, coin.displayName)
    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(CoinlyDimens.CardCornerRadius),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = listOfNotNull(description, availableText).joinToString(", ") },
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CoinIcon(coin = coin, size = 40.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(coin.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    availableText?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_expand_more),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Coin.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${option.displayName} (${option.symbol})") },
                    leadingIcon = { CoinIcon(coin = option, size = 28.dp) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun FractionShortcuts(enabled: Boolean, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FRACTIONS.forEach { percent ->
            OutlinedButton(
                onClick = { onSelect(percent) },
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = if (percent == 100) stringResource(R.string.trade_max) else stringResource(R.string.trade_percent, percent),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PriceAndFee(uiState: TradeUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = uiState.price?.let { stringResource(R.string.trade_price, uiState.coin.symbol, it) }.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = uiState.fee?.let { stringResource(R.string.trade_fee, it) }.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Keypad(onKey: (KeypadKey) -> Unit, modifier: Modifier = Modifier) {
    val rows = listOf(
        listOf(KeypadKey.Digit(1), KeypadKey.Digit(2), KeypadKey.Digit(3)),
        listOf(KeypadKey.Digit(4), KeypadKey.Digit(5), KeypadKey.Digit(6)),
        listOf(KeypadKey.Digit(7), KeypadKey.Digit(8), KeypadKey.Digit(9)),
        listOf(KeypadKey.DecimalPoint, KeypadKey.Digit(0), KeypadKey.Backspace),
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.SpaceEvenly) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { key -> KeypadButton(key = key, onClick = { onKey(key) }, modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun KeypadButton(key: KeypadKey, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = when (key) {
        KeypadKey.Backspace -> stringResource(R.string.trade_key_delete)
        KeypadKey.DecimalPoint -> stringResource(R.string.trade_key_decimal)
        is KeypadKey.Digit -> key.value.toString()
    }
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when (key) {
            KeypadKey.Backspace -> Icon(painterResource(R.drawable.ic_backspace), contentDescription = null)
            KeypadKey.DecimalPoint -> Text(".", style = MaterialTheme.typography.headlineMedium)
            is KeypadKey.Digit -> Text(key.value.toString(), style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun ConfirmButton(uiState: TradeUiState, onConfirm: () -> Unit) {
    Button(
        onClick = onConfirm,
        enabled = uiState.canConfirm,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(vertical = 16.dp)
            .heightIn(min = CoinlyDimens.PillButtonHeight),
    ) {
        if (uiState.isSubmitting) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = LocalContentColor.current, strokeWidth = 2.dp)
        } else {
            val label = if (uiState.side == OrderSide.BUY) R.string.trade_confirm_buy else R.string.trade_confirm_sell
            Text(stringResource(label, uiState.orderAmount.orEmpty()), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@StringRes
private fun OrderSide.label(): Int = when (this) {
    OrderSide.BUY -> R.string.home_action_buy
    OrderSide.SELL -> R.string.home_action_sell
}

/** Messages take the available balance as an argument; those that don't need it ignore it. */
@StringRes
private fun OrderError.messageRes(): Int = when (this) {
    OrderError.EMPTY -> R.string.trade_error_empty
    OrderError.BELOW_MINIMUM -> R.string.trade_error_minimum
    OrderError.INSUFFICIENT_CASH -> R.string.trade_error_cash
    OrderError.INSUFFICIENT_HOLDINGS -> R.string.trade_error_holdings
    OrderError.NOT_TRADABLE -> R.string.trade_error_not_tradable
    OrderError.PRICE_UNAVAILABLE -> R.string.trade_error_price
}

private val FRACTIONS = listOf(25, 50, 75, 100)

@Preview(showBackground = true, backgroundColor = 0xFF111318, heightDp = 860)
@Composable
private fun TradeContentPreview() {
    CoinlyTheme {
        TradeContent(
            uiState = TradeUiState(
                side = OrderSide.BUY,
                coin = Coin.BTC,
                amount = "$500",
                equivalent = "0.007520 BTC",
                available = "$8,412.30",
                price = "$66,420.50",
                fee = "$0.50",
                orderAmount = "0.007520 BTC",
                canConfirm = true,
            ),
            onEvent = {},
            onClose = {},
        )
    }
}
