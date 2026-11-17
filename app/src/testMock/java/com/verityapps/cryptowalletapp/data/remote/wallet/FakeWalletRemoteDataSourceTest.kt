package com.verityapps.cryptowalletapp.data.remote.wallet

import com.verityapps.cryptowalletapp.data.mapper.hexToBigInteger
import com.verityapps.cryptowalletapp.data.mapper.toEntity
import com.verityapps.cryptowalletapp.data.mapper.toTokenAmount
import com.verityapps.cryptowalletapp.data.mapper.weiHexToEth
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import java.io.File
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeWalletRemoteDataSourceTest {

    private val fixtures = FixtureReader { File("src/mock/assets/fixtures/$it").readText() }

    @Test
    fun `fixtures decode and convert to the expected balances`() = runTest {
        val dataSource = dataSource()

        val eth = weiHexToEth(dataSource.getBalance(ADDRESS))
        val usdc = dataSource.getTokenBalances(ADDRESS, listOf(SEPOLIA_USDC_CONTRACT)).tokenBalances.single()

        assertEquals(BigDecimal("0.4231"), eth)
        assertEquals(BigDecimal("250.5"), hexToBigInteger(usdc.tokenBalance!!).toTokenAmount(6))
    }

    @Test
    fun `transfers use the requested address and are filtered by direction`() = runTest {
        val dataSource = dataSource()

        val incoming = dataSource.getAssetTransfers(fromAddress = null, toAddress = ADDRESS).transfers
        val outgoing = dataSource.getAssetTransfers(fromAddress = ADDRESS, toAddress = null).transfers

        assertTrue(incoming.all { it.to == ADDRESS })
        assertTrue(outgoing.all { it.from == ADDRESS })
        assertEquals(3, incoming.size)
        assertEquals(1, outgoing.size)
        val tracked = (incoming + outgoing).mapNotNull { it.toEntity(walletId = 1, walletAddress = ADDRESS) }
        assertEquals(3, tracked.size)
    }

    @Test
    fun `unrequested token contracts are not returned`() = runTest {
        assertTrue(dataSource().getTokenBalances(ADDRESS, emptyList()).tokenBalances.isEmpty())
    }

    private fun kotlinx.coroutines.test.TestScope.dataSource() =
        FakeWalletRemoteDataSource(fixtures, Json { ignoreUnknownKeys = true }, UnconfinedTestDispatcher(testScheduler))

    private companion object {
        const val ADDRESS = "0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"
    }
}
