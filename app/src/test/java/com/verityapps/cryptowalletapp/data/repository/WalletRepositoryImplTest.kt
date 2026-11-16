package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.data.remote.demo.DemoAccountDataSource
import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoAccountDto
import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoOrderDto
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.testutil.FakeWalletDao
import java.io.IOException
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WalletRepositoryImplTest {

    private val dao = FakeWalletDao()
    private var now = 1_000_000L
    private var demoCalls = 0
    private var demoError: Exception? = null
    private val demoSource = object : DemoAccountDataSource {
        override suspend fun getDemoAccount(): DemoAccountDto {
            demoCalls++
            demoError?.let { throw it }
            return DemoAccountDto(
                startingCashUsd = "10000.00",
                orders = listOf(
                    DemoOrderDto("ETH", "BUY", "0.7", "2750.84", minutesAgo = 60),
                    DemoOrderDto("ETH", "SELL", "0.5", "3156.16", minutesAgo = 10),
                ),
            )
        }
    }

    private fun TestScope.repository(): WalletRepositoryImpl {
        val clock = object : Clock() {
            override fun getZone() = ZoneOffset.UTC
            override fun withZone(zone: java.time.ZoneId?) = this
            override fun instant(): Instant = Instant.ofEpochMilli(now)
        }
        return WalletRepositoryImpl(dao, demoSource, clock, UnconfinedTestDispatcher(testScheduler))
    }

    @Test
    fun `no wallet is active at first`() = runTest {
        repository().observeActiveWallet().test {
            assertNull(awaitItem())
        }
    }

    @Test
    fun `adding an address saves it and makes it active`() = runTest {
        val repository = repository()

        val wallet = repository.addReadOnlyWallet(ADDRESS).getOrThrow()

        assertEquals(WalletType.READ_ONLY, wallet.type)
        assertEquals(ADDRESS, wallet.address)
        repository.observeActiveWallet().test {
            assertEquals(wallet.id, awaitItem()?.id)
        }
    }

    @Test
    fun `adding a known address in another case reactivates it instead of duplicating`() = runTest {
        val repository = repository()
        val first = repository.addReadOnlyWallet(ADDRESS).getOrThrow()
        now += 1_000
        repository.startDemoAccount().getOrThrow()
        now += 1_000

        val again = repository.addReadOnlyWallet(ADDRESS.uppercase().replace("0X", "0x")).getOrThrow()

        assertEquals(first.id, again.id)
        assertEquals(2, dao.wallets.value.size)
        repository.observeActiveWallet().test {
            assertEquals(first.id, awaitItem()?.id)
        }
    }

    @Test
    fun `demo account is seeded with starting cash and priced orders`() = runTest {
        val wallet = repository().startDemoAccount().getOrThrow()

        assertEquals(WalletType.DEMO, wallet.type)
        assertEquals(BigDecimal("10000.00"), wallet.startingCashUsd)
        val orders = dao.orders.value
        assertEquals(2, orders.size)
        assertTrue(orders.all { it.walletId == wallet.id })
        assertEquals(BigDecimal("1927.52"), orders[0].totalUsd)
        assertEquals(now - 60 * 60_000L, orders[0].executedAtMs)
    }

    @Test
    fun `starting the demo again reuses the existing account`() = runTest {
        val repository = repository()
        val first = repository.startDemoAccount().getOrThrow()

        val second = repository.startDemoAccount().getOrThrow()

        assertEquals(first.id, second.id)
        assertEquals(1, demoCalls)
        assertEquals(2, dao.orders.value.size)
    }

    @Test
    fun `seed failure is reported and nothing is saved`() = runTest {
        demoError = IOException("fixture missing")

        val result = repository().startDemoAccount()

        assertTrue(result.isFailure)
        assertTrue(dao.wallets.value.isEmpty())
    }

    private companion object {
        const val ADDRESS = "0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"
    }
}
