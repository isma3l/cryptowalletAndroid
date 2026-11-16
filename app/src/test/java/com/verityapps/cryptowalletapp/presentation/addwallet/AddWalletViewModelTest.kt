package com.verityapps.cryptowalletapp.presentation.addwallet

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AddressError
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.usecase.wallet.AddReadOnlyWalletUseCase
import com.verityapps.cryptowalletapp.domain.usecase.wallet.AddWalletResult
import com.verityapps.cryptowalletapp.domain.usecase.wallet.StartDemoAccountUseCase
import com.verityapps.cryptowalletapp.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddWalletViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val addWallet: AddReadOnlyWalletUseCase = mockk()
    private val startDemo: StartDemoAccountUseCase = mockk()
    private val wallet = Wallet(1, WalletType.READ_ONLY, "0x", null, Instant.EPOCH)
    private val viewModel by lazy { AddWalletViewModel(addWallet, startDemo) }

    @Test
    fun `typing updates the address and clears previous errors`() {
        coEvery { addWallet(any()) } returns AddWalletResult.InvalidAddress(AddressError.WRONG_LENGTH)
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0x1"))
        viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)

        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0x12"))

        assertEquals(AddWalletUiState(address = "0x12"), viewModel.uiState.value)
    }

    @Test
    fun `submit is only possible with some text`() {
        assertFalse(viewModel.uiState.value.canSubmit)
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0x"))
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `invalid address shows the validation error`() {
        coEvery { addWallet("0x1") } returns AddWalletResult.InvalidAddress(AddressError.WRONG_LENGTH)
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0x1"))

        viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)

        assertEquals(AddressError.WRONG_LENGTH, viewModel.uiState.value.addressError)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun `added wallet resets the form and closes the sheet`() = runTest {
        coEvery { addWallet(any()) } returns AddWalletResult.Added(wallet)
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0xabc"))

        viewModel.effects.test {
            viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)

            assertEquals(AddWalletUiEffect.WalletAdded, awaitItem())
            assertEquals(AddWalletUiState(), viewModel.uiState.value)
        }
    }

    @Test
    fun `save failure shows a generic error and keeps the address`() {
        coEvery { addWallet(any()) } returns AddWalletResult.Failed(IOException())
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0xabc"))

        viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)

        assertTrue(viewModel.uiState.value.submitFailed)
        assertEquals("0xabc", viewModel.uiState.value.address)
    }

    @Test
    fun `demo account closes the sheet on success`() = runTest {
        coEvery { startDemo() } returns Result.success(wallet.copy(type = WalletType.DEMO))

        viewModel.effects.test {
            viewModel.onEvent(AddWalletUiEvent.TryDemoClicked)
            assertEquals(AddWalletUiEffect.WalletAdded, awaitItem())
        }
    }

    @Test
    fun `demo failure shows a generic error`() {
        coEvery { startDemo() } returns Result.failure(IOException())

        viewModel.onEvent(AddWalletUiEvent.TryDemoClicked)

        assertTrue(viewModel.uiState.value.submitFailed)
    }

    @Test
    fun `actions are ignored while one is in progress`() {
        val pending = CompletableDeferred<AddWalletResult>()
        coEvery { addWallet(any()) } coAnswers { pending.await() }
        viewModel.onEvent(AddWalletUiEvent.AddressChanged("0xabc"))

        viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)
        viewModel.onEvent(AddWalletUiEvent.AddAddressClicked)
        viewModel.onEvent(AddWalletUiEvent.TryDemoClicked)

        assertTrue(viewModel.uiState.value.isSubmitting)
        coVerify(exactly = 1) { addWallet(any()) }
        coVerify(exactly = 0) { startDemo() }
        pending.complete(AddWalletResult.Added(wallet))
    }
}
