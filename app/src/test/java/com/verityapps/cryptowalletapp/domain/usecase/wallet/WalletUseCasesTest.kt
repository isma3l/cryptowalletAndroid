package com.verityapps.cryptowalletapp.domain.usecase.wallet

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.AddressError
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WalletUseCasesTest {

    private val repository: WalletRepository = mockk()
    private val addWallet = AddReadOnlyWalletUseCase(ValidateAddressUseCase(), repository)
    private val wallet = Wallet(1, WalletType.READ_ONLY, VALID_ADDRESS, null, Instant.EPOCH)

    @Test
    fun `valid address is trimmed and saved`() = runTest {
        coEvery { repository.addReadOnlyWallet(VALID_ADDRESS) } returns Result.success(wallet)

        val result = addWallet("  $VALID_ADDRESS ")

        assertEquals(AddWalletResult.Added(wallet), result)
    }

    @Test
    fun `invalid address is rejected without touching the repository`() = runTest {
        val result = addWallet("0x123")

        assertEquals(AddWalletResult.InvalidAddress(AddressError.WRONG_LENGTH), result)
        coVerify(exactly = 0) { repository.addReadOnlyWallet(any()) }
    }

    @Test
    fun `repository failures are reported`() = runTest {
        val error = IOException("disk full")
        coEvery { repository.addReadOnlyWallet(any()) } returns Result.failure(error)

        assertEquals(AddWalletResult.Failed(error), addWallet(VALID_ADDRESS))
    }

    @Test
    fun `start demo account delegates to the repository`() = runTest {
        val demo = wallet.copy(type = WalletType.DEMO, address = null)
        coEvery { repository.startDemoAccount() } returns Result.success(demo)

        assertEquals(demo, StartDemoAccountUseCase(repository)().getOrNull())
    }

    @Test
    fun `observe active wallet emits repository values`() = runTest {
        every { repository.observeActiveWallet() } returns flowOf(null, wallet)

        ObserveActiveWalletUseCase(repository)().test {
            assertEquals(null, awaitItem())
            assertEquals(wallet, awaitItem())
            awaitComplete()
        }
    }

    private companion object {
        const val VALID_ADDRESS = "0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"
    }
}
