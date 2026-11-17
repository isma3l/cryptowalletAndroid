package com.verityapps.cryptowalletapp.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyDimens
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.presentation.common.ChangeIndicator
import com.verityapps.cryptowalletapp.presentation.common.CoinIcon
import com.verityapps.cryptowalletapp.presentation.common.SoonBadge
import com.verityapps.cryptowalletapp.presentation.common.Sparkline
import com.verityapps.cryptowalletapp.presentation.common.Trend
import com.verityapps.cryptowalletapp.presentation.common.color
import com.verityapps.cryptowalletapp.presentation.common.describe
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun NetworkChip(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(CoinlyTheme.extendedColors.positive, CircleShape),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.home_network_sepolia),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun BalanceHeader(portfolio: PortfolioUi, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_total_balance),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = portfolio.totalBalance,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val (container, content) = when (portfolio.changeTrend) {
                Trend.UP -> CoinlyTheme.extendedColors.positiveContainer to CoinlyTheme.extendedColors.onPositiveContainer
                Trend.DOWN -> CoinlyTheme.extendedColors.negativeContainer to CoinlyTheme.extendedColors.onNegativeContainer
                Trend.FLAT -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(shape = RoundedCornerShape(8.dp), color = container) {
                ChangeIndicator(
                    value = stringResource(R.string.home_change_today, portfolio.change),
                    trend = portfolio.changeTrend,
                    color = content,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            if (portfolio.isSimulated) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = stringResource(R.string.home_simulated),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        portfolio.cachedAt?.let { cachedAt ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_markets_updated, rememberShortTime(cachedAt)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun QuickActions(
    canTrade: Boolean,
    onTrade: (OrderSide) -> Unit,
    onWallets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (canTrade) Arrangement.SpaceBetween else Arrangement.Start,
    ) {
        if (canTrade) {
            QuickAction(
                label = R.string.home_action_buy,
                icon = R.drawable.ic_add,
                highlighted = true,
                onClick = { onTrade(OrderSide.BUY) },
            )
            QuickAction(label = R.string.home_action_sell, icon = R.drawable.ic_remove, onClick = { onTrade(OrderSide.SELL) })
            QuickAction(label = R.string.home_action_swap, icon = R.drawable.ic_swap_horiz, onClick = null)
        }
        QuickAction(label = R.string.home_action_wallets, icon = R.drawable.ic_wallet, onClick = onWallets)
    }
}

/** A null [onClick] renders the action as a disabled placeholder with a "Soon" badge. */
@Composable
private fun QuickAction(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    onClick: (() -> Unit)?,
    highlighted: Boolean = false,
) {
    val enabled = onClick != null
    val container = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
    val content = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    Column(
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.Button) { onClick?.invoke() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(container.copy(alpha = container.alpha * alpha), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = content.copy(alpha = alpha))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
        )
        if (!enabled) {
            Spacer(modifier = Modifier.height(4.dp))
            SoonBadge()
        }
    }
}

@Composable
fun SectionHeader(@StringRes title: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun AssetsPager(
    assets: List<AssetCardUi>,
    onOpenCoin: (Coin) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { assets.size }
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(168.dp),
            pageSpacing = 12.dp,
            contentPadding = PaddingValues(horizontal = 16.dp),
            key = { assets[it].coin },
        ) { page ->
            AssetCard(asset = assets[page], onClick = { onOpenCoin(assets[page].coin) })
        }
        if (assets.size > 1) {
            Spacer(modifier = Modifier.height(16.dp))
            PageIndicator(
                pageCount = assets.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun AssetCard(asset: AssetCardUi, onClick: () -> Unit) {
    val description = stringResource(
        R.string.asset_card_description,
        asset.name,
        asset.value,
        asset.amount,
        asset.trend.describe(asset.change),
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(CoinlyDimens.CardCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
    ) {
        // The card's description replaces the individual texts; the click action stays on the Surface.
        Column(modifier = Modifier.padding(16.dp).clearAndSetSemantics {}) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoinIcon(coin = asset.coin, size = 36.dp)
                Spacer(modifier = Modifier.weight(1f))
                ChangeIndicator(value = asset.change, trend = asset.trend, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = asset.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = asset.value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = asset.amount,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Sparkline(
                points = asset.sparkline,
                color = if (asset.trend == Trend.FLAT) MaterialTheme.colorScheme.outline else asset.trend.color(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
            )
        }
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (selected) 16.dp else 6.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        CircleShape,
                    ),
            )
        }
    }
}

@Composable
fun ActivityRow(activity: ActivityRowUi, modifier: Modifier = Modifier) {
    val title = stringResource(activity.type.titleRes(), activity.coinName)
    val date = activity.date.label()
    val description = stringResource(R.string.activity_row_description, title, activity.amount, date, activity.value)
    // The arrow follows the crypto: it comes in on a buy or receive and goes out on a sell or send.
    val cryptoIn = activity.type == ActivityType.BUY || activity.type == ActivityType.RECEIVE
    val (iconContainer, iconTint, icon) = if (cryptoIn) {
        Triple(CoinlyTheme.extendedColors.positiveContainer, CoinlyTheme.extendedColors.positive, R.drawable.ic_arrow_downward)
    } else {
        Triple(CoinlyTheme.extendedColors.negativeContainer, CoinlyTheme.extendedColors.negative, R.drawable.ic_arrow_upward)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.activity_detail, activity.amount, date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = activity.value,
            style = MaterialTheme.typography.titleMedium,
            color = if (activity.isInflow) CoinlyTheme.extendedColors.positive else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@StringRes
private fun ActivityType.titleRes(): Int = when (this) {
    ActivityType.BUY -> R.string.activity_bought
    ActivityType.SELL -> R.string.activity_sold
    ActivityType.RECEIVE -> R.string.activity_received
    ActivityType.SEND -> R.string.activity_sent
}

@Composable
private fun ActivityDate.label(): String = when (this) {
    ActivityDate.Today -> stringResource(R.string.activity_today)
    ActivityDate.Yesterday -> stringResource(R.string.activity_yesterday)
    is ActivityDate.On -> remember(date) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(date) }
}

@Composable
fun rememberShortTime(instant: Instant): String = remember(instant) {
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault())
        .format(instant)
}

private const val DISABLED_ALPHA = 0.38f
