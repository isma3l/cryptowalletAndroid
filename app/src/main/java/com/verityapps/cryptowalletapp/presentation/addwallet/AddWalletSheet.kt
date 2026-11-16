package com.verityapps.cryptowalletapp.presentation.addwallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verityapps.cryptowalletapp.R
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyDimens
import com.verityapps.cryptowalletapp.core.designsystem.CoinlyTheme
import com.verityapps.cryptowalletapp.domain.model.AddressError
import com.verityapps.cryptowalletapp.presentation.common.ObserveAsEffects
import com.verityapps.cryptowalletapp.presentation.common.SoonBadge
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWalletSheet(
    onDismiss: () -> Unit,
    viewModel: AddWalletViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ObserveAsEffects(viewModel.effects) { effect ->
        when (effect) {
            AddWalletUiEffect.WalletAdded -> {
                sheetState.hide()
                onDismiss()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        AddWalletSheetContent(uiState = uiState, onEvent = viewModel::onEvent)
    }
}

@Composable
fun AddWalletSheetContent(
    uiState: AddWalletUiState,
    onEvent: (AddWalletUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.add_wallet_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.add_wallet_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(24.dp))
        ConnectWalletItem()
        Spacer(modifier = Modifier.height(24.dp))
        OrDivider()
        Spacer(modifier = Modifier.height(16.dp))
        AddressField(
            address = uiState.address,
            error = uiState.addressError,
            submitFailed = uiState.submitFailed,
            enabled = !uiState.isSubmitting,
            onAddressChange = { onEvent(AddWalletUiEvent.AddressChanged(it)) },
            onSubmit = { if (uiState.canSubmit) onEvent(AddWalletUiEvent.AddAddressClicked) },
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onEvent(AddWalletUiEvent.AddAddressClicked) },
            enabled = uiState.canSubmit,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CoinlyDimens.PillButtonHeight),
        ) {
            if (uiState.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(stringResource(R.string.add_wallet_add_address), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = { onEvent(AddWalletUiEvent.TryDemoClicked) },
            enabled = !uiState.isSubmitting,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.home_try_demo), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ConnectWalletItem() {
    // WalletConnect isn't available yet: shown for discovery, announced as disabled.
    Surface(
        shape = RoundedCornerShape(CoinlyDimens.CardCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { disabled() },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_wallet_connect_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.add_wallet_connect_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SoonBadge()
        }
    }
}

@Composable
private fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.add_wallet_or_paste),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun AddressField(
    address: String,
    error: AddressError?,
    submitFailed: Boolean,
    enabled: Boolean,
    onAddressChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val errorText = when {
        error != null -> stringResource(error.messageRes())
        submitFailed -> stringResource(R.string.add_wallet_error_generic)
        else -> null
    }

    OutlinedTextField(
        value = address,
        onValueChange = onAddressChange,
        enabled = enabled,
        label = { Text(stringResource(R.string.add_wallet_address_label)) },
        singleLine = true,
        isError = errorText != null,
        supportingText = { Text(errorText ?: stringResource(R.string.add_wallet_address_helper)) },
        trailingIcon = {
            IconButton(
                onClick = {
                    scope.launch {
                        val clip = clipboard.getClipEntry()?.clipData
                        val text = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)
                        if (!text.isNullOrBlank()) onAddressChange(text.toString().trim())
                    }
                },
                enabled = enabled,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_content_paste),
                    contentDescription = stringResource(R.string.add_wallet_paste),
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun AddressError.messageRes(): Int = when (this) {
    AddressError.EMPTY -> R.string.add_wallet_error_empty
    AddressError.MISSING_PREFIX -> R.string.add_wallet_error_prefix
    AddressError.INVALID_CHARACTERS -> R.string.add_wallet_error_characters
    AddressError.WRONG_LENGTH -> R.string.add_wallet_error_length
}

@Preview(showBackground = true, backgroundColor = 0xFF1D2024)
@Composable
private fun AddWalletSheetContentPreview() {
    CoinlyTheme {
        AddWalletSheetContent(
            uiState = AddWalletUiState(address = "0x4f3a", addressError = AddressError.WRONG_LENGTH),
            onEvent = {},
        )
    }
}
