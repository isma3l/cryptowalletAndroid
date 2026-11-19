package com.verityapps.cryptowalletapp.presentation.coindetail

import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyDimens
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.ChartRange
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.presentation.common.ChangeIndicator
import com.verityapps.cryptowalletapp.presentation.common.CoinIcon
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.presentation.common.color
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun CoinDetailScreen(
    onBack: () -> Unit,
    onTrade: (OrderSide) -> Unit,
    viewModel: CoinDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CoinDetailContent(uiState = uiState, onEvent = viewModel::onEvent, onBack = onBack, onTrade = onTrade)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinDetailContent(
    uiState: CoinDetailUiState,
    onEvent: (CoinDetailUiEvent) -> Unit,
    onBack: () -> Unit,
    onTrade: (OrderSide) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.common_back))
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(coin = uiState.coin, size = 32.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(uiState.coin.displayName, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.coin.symbol,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = { FavoriteButton(isFavorite = uiState.isFavorite, onToggle = { onEvent(CoinDetailUiEvent.FavoriteToggled) }) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (uiState.canTrade) {
                TradeBar(canSell = uiState.canSell, onTrade = onTrade)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            PriceHeader(uiState = uiState, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(16.dp))
            ChartSection(uiState = uiState)
            Spacer(modifier = Modifier.height(16.dp))
            RangeSelector(
                selected = uiState.selectedRange,
                onSelect = { onEvent(CoinDetailUiEvent.RangeSelected(it)) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            uiState.position?.let { position ->
                Spacer(modifier = Modifier.height(24.dp))
                PositionCard(position = position, modifier = Modifier.padding(horizontal = 16.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onToggle: () -> Unit) {
    IconToggleButton(checked = isFavorite, onCheckedChange = { onToggle() }) {
        Icon(
            painter = painterResource(if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star),
            contentDescription = stringResource(R.string.coin_detail_favorite),
            tint = if (isFavorite) CoinlyTheme.extendedColors.bitcoin else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PriceHeader(uiState: CoinDetailUiState, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = uiState.price ?: "—",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(12.dp))
        uiState.rangeChange?.let { change ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (container, content) = when (uiState.rangeTrend) {
                    Trend.UP -> CoinlyTheme.extendedColors.positiveContainer to CoinlyTheme.extendedColors.onPositiveContainer
                    Trend.DOWN -> CoinlyTheme.extendedColors.negativeContainer to CoinlyTheme.extendedColors.onNegativeContainer
                    Trend.FLAT -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
                }
                val period = stringResource(uiState.selectedRange.periodLabel())
                Surface(shape = RoundedCornerShape(8.dp), color = container) {
                    ChangeIndicator(
                        value = change,
                        trend = uiState.rangeTrend,
                        color = content,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = period,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ChartSection(uiState: CoinDetailUiState) {
    val summary = uiState.chartSummary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CHART_HEIGHT),
        contentAlignment = Alignment.Center,
    ) {
        if (summary == null) {
            CircularProgressIndicator()
        } else {
            val period = stringResource(uiState.selectedRange.periodLabel())
            val description = stringResource(
                R.string.coin_detail_chart_description,
                period,
                summary.start,
                summary.end,
                summary.low,
                summary.high,
            )
            val formatter = rememberChartTimeFormatter(uiState.selectedRange)
            PriceChart(
                points = uiState.chart,
                lineColor = if (uiState.rangeTrend == Trend.FLAT) MaterialTheme.colorScheme.outline else uiState.rangeTrend.color(),
                formatTime = { formatter.format(it) },
                description = description,
                selectionKey = uiState.selectedRange,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun rememberChartTimeFormatter(range: ChartRange): DateTimeFormatter =
    remember(range) {
        val formatter = when (range) {
            ChartRange.DAY, ChartRange.WEEK -> DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        }
        formatter.withZone(ZoneId.systemDefault())
    }

@Composable
private fun RangeSelector(
    selected: ChartRange,
    onSelect: (ChartRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ChartRange.entries.forEach { range ->
            val description = stringResource(range.periodLabel())
            FilterChip(
                selected = range == selected,
                onClick = { onSelect(range) },
                label = {
                    Text(
                        text = stringResource(range.shortLabel()),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = description },
            )
        }
    }
}

@Composable
private fun PositionCard(position: PositionUi, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CoinlyDimens.CardCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.coin_detail_your_position),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                PositionStat(R.string.coin_detail_holdings, position.holdings, Modifier.weight(1f))
                PositionStat(R.string.coin_detail_value, position.value, Modifier.weight(1f))
            }
            if (position.averageBuyPrice != null && position.profitLoss != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    PositionStat(R.string.coin_detail_average_price, position.averageBuyPrice, Modifier.weight(1f))
                    val label = stringResource(R.string.coin_detail_profit_loss)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ChangeIndicator(
                            value = position.profitLoss,
                            trend = position.profitTrend,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PositionStat(@StringRes label: Int, value: String, modifier: Modifier = Modifier) {
    val labelText = stringResource(label)
    Column(modifier = modifier.clearAndSetSemantics { contentDescription = "$labelText, $value" }) {
        Text(labelText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun TradeBar(canSell: Boolean, onTrade: (OrderSide) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = { onTrade(OrderSide.SELL) },
            enabled = canSell,
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = CoinlyDimens.PillButtonHeight),
        ) {
            Text(stringResource(R.string.home_action_sell), style = MaterialTheme.typography.titleMedium)
        }
        Button(
            onClick = { onTrade(OrderSide.BUY) },
            shape = CircleShape,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = CoinlyDimens.PillButtonHeight),
        ) {
            Text(stringResource(R.string.home_action_buy), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@StringRes
private fun ChartRange.shortLabel(): Int = when (this) {
    ChartRange.DAY -> R.string.range_1d
    ChartRange.WEEK -> R.string.range_1w
    ChartRange.MONTH -> R.string.range_1m
    ChartRange.YEAR -> R.string.range_1y
    ChartRange.ALL -> R.string.range_all
}

@StringRes
private fun ChartRange.periodLabel(): Int = when (this) {
    ChartRange.DAY -> R.string.range_period_day
    ChartRange.WEEK -> R.string.range_period_week
    ChartRange.MONTH -> R.string.range_period_month
    ChartRange.YEAR -> R.string.range_period_year
    ChartRange.ALL -> R.string.range_period_all
}

private val CHART_HEIGHT = 260.dp

@Preview(showBackground = true, backgroundColor = 0xFF111318, heightDp = 900)
@Composable
private fun CoinDetailContentPreview() {
    val now = Instant.parse("2026-11-12T12:00:00Z")
    val prices = listOf(64850f, 65100f, 64900f, 65400f, 65300f, 65980f, 66200f, 66420.5f)
    CoinlyTheme {
        CoinDetailContent(
            uiState = CoinDetailUiState(
                coin = Coin.BTC,
                price = "$66,420.50",
                rangeChange = "$1,570.50 · 2.4%",
                rangeTrend = Trend.UP,
                chart = prices.mapIndexed { i, p -> ChartPointUi(now.minusSeconds((prices.size - i) * 3600L * 20), p, "$${p.toInt()}") },
                chartSummary = ChartSummaryUi("$64,850", "$66,420", "$64,850", "$66,420"),
                position = PositionUi("0.05 BTC", "$3,321.03", "$65,962.00", "$22.93", Trend.UP),
                canTrade = true,
                canSell = true,
            ),
            onEvent = {},
            onBack = {},
            onTrade = {},
        )
    }
}
