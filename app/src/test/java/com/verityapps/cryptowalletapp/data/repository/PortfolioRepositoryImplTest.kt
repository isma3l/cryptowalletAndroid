package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.data.local.entity.OnchainBalanceEntity
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.remote.wallet.SEPOLIA_USDC_CONTRACT
import com.verityapps.cryptowalletapp.data.remote.wallet.WalletRemoteDataSource
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransferDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransfersDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.RawContractDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TokenBalanceDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TokenBalancesDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TransferMetadataDto
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.testutil.FakePortfolioDao
import com.verityapps.cryptowalletapp.testutil.awaitItemMatching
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
class PortfolioRepositoryImplTest {

    private val dao = FakePortfolioDao()
    private val clock = Clock.fixed(Instant.ofEpochMilli(NOW), ZoneOffset.UTC)
    private val remote = FakeRemote()

    private fun TestScope.repository() =
        PortfolioRepositoryImpl(dao, remote, clock, UnconfinedTestDispatcher(testScheduler))

    @Test
    fun `demo portfolio is computed from its orders`() = runTest {
        dao.orders.value = listOf(
            order(id = 1, coin = "ETH", side = "BUY", amount = "0.7", total = "1927.52", at = 1),
            order(id = 2, coin = "ETH", side = "SELL", amount = "0.5", total = "1576.50", at = 2),
            order(id = 3, coin = "BTC", side = "BUY", amount = "0.1", total = "100", at = 3, walletId = 99),
        )

        repository().observePortfolio(demoWallet).test {
            val portfolio = awaitItem()

            assertEquals(BigDecimal("9648.98"), portfolio.cashUsd)
            assertEquals(mapOf(Coin.ETH to BigDecimal("0.2")), portfolio.holdings)
            assertEquals(listOf("order-2", "order-1"), portfolio.activity.map { it.id })
            assertNull(portfolio.cachedAt)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `demo portfolio updates when an order is added`() = runTest {
        repository().observePortfolio(demoWallet).test {
            assertEquals(BigDecimal("10000.00"), awaitItem().cashUsd)

            dao.orders.value = listOf(order(id = 1, coin = "BTC", side = "BUY", amount = "0.01", total = "664.87", at = 1))

            assertEquals(BigDecimal("9335.13"), awaitItem().cashUsd)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `read-only wallet is refreshed from the network into the cache`() = runTest {
        repository().observePortfolio(readOnlyWallet).test {
            val portfolio = awaitItemMatching { it.holdings.isNotEmpty() }

            assertEquals(BigDecimal("0.4231"), portfolio.holdings[Coin.ETH])
            assertEquals(BigDecimal("250.5"), portfolio.holdings[Coin.USDC])
            assertNull(portfolio.cashUsd)
            assertEquals(listOf(ActivityType.RECEIVE), portfolio.activity.map { it.type })
            assertNull(portfolio.cachedAt)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(2, dao.balances.value.size)
        assertTrue(dao.balances.value.all { it.updatedAtMs == NOW })
    }

    @Test
    fun `nothing is emitted before the first refresh when there is no cache`() = runTest {
        remote.balanceDelayed = true

        repository().observePortfolio(readOnlyWallet).test {
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `cached balances are shown with their age when the refresh fails`() = runTest {
        dao.balances.value = listOf(OnchainBalanceEntity(readOnlyWallet.id, "ETH", BigDecimal("1.5"), 1_234L))
        remote.error = IOException("offline")

        repository().observePortfolio(readOnlyWallet).test {
            val portfolio = awaitItemMatching { it.cachedAt != null }

            assertEquals(BigDecimal("1.5"), portfolio.holdings[Coin.ETH])
            assertEquals(Instant.ofEpochMilli(1_234L), portfolio.cachedAt)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `failed refresh without cache emits an empty wallet instead of hanging`() = runTest {
        remote.error = IOException("offline")

        repository().observePortfolio(readOnlyWallet).test {
            val portfolio = awaitItem()
            assertTrue(portfolio.holdings.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeRemote : WalletRemoteDataSource {
        var error: Exception? = null
        var balanceDelayed = false

        override suspend fun getBalance(address: String): String {
            error?.let { throw it }
            if (balanceDelayed) kotlinx.coroutines.awaitCancellation()
            return "0x5df27355477c000"
        }

        override suspend fun getTokenBalances(address: String, contractAddresses: List<String>) =
            TokenBalancesDto(address, listOf(TokenBalanceDto(SEPOLIA_USDC_CONTRACT, "0xeee53a0")))

        override suspend fun getAssetTransfers(fromAddress: String?, toAddress: String?): AssetTransfersDto =
            if (toAddress != null) {
                AssetTransfersDto(
                    listOf(
                        AssetTransferDto(
                            uniqueId = "t1",
                            hash = "0x1",
                            from = "0xfaucet",
                            to = toAddress,
                            category = "external",
                            rawContract = RawContractDto(value = "0x6f05b59d3b20000", decimal = "0x12"),
                            metadata = TransferMetadataDto("2026-10-28T09:14:36.000Z"),
                        ),
                    ),
                )
            } else {
                AssetTransfersDto(emptyList())
            }
    }

    private fun order(id: Long, coin: String, side: String, amount: String, total: String, at: Long, walletId: Long = 1) =
        OrderEntity(id, walletId, coin, side, BigDecimal(amount), BigDecimal.ONE, BigDecimal.ZERO, BigDecimal(total), at)

    private companion object {
        const val NOW = 1_767_225_600_000L
        val demoWallet = Wallet(1, WalletType.DEMO, null, BigDecimal("10000.00"), Instant.EPOCH)
        val readOnlyWallet = Wallet(2, WalletType.READ_ONLY, "0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21", null, Instant.EPOCH)
    }
}
