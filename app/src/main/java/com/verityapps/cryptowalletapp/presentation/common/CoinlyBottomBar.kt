package com.verityapps.cryptowalletapp.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.verityapps.cryptowalletapp.R

enum class TopLevelDestination(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    val enabled: Boolean,
) {
    HOME(R.string.nav_home, R.drawable.ic_home, enabled = true),
    MARKETS(R.string.nav_markets, R.drawable.ic_show_chart, enabled = false),
    ACTIVITY(R.string.nav_activity, R.drawable.ic_schedule, enabled = false),
    PROFILE(R.string.nav_profile, R.drawable.ic_person, enabled = false),
}

/** Only Home has a screen for now; the other destinations stay visible but disabled. */
@Composable
fun CoinlyBottomBar(
    selected: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onSelect(destination) },
                enabled = destination.enabled,
                icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                label = { Text(stringResource(destination.label)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}
