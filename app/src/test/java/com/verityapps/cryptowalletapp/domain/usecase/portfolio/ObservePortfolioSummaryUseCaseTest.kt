package com.verityapps.cryptowalletapp.domain.usecase.portfolio

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketCoin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.Portfolio
import com.verityapps.cryptowalletapp.domain.model.Wallet
import com.verityapps.cryptowalletapp.domain.model.WalletType
import com.verityapps.cryptowalletapp.domain.repository.MarketRepository
import com.verityapps.cryptowalletapp.domain.repository.PortfolioRepository
import com.verityapps.cryptowalletapp.domain.repository.WalletRepository
import io.mockk.every
import io.mockk.mockk
import java.math.BigDecimal
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObservePortfolioSummaryUseCaseTest {

    private val activeWallet = MutableStateFlow<Wallet?>(null)
    private val prices = MutableStateFlow(overview(price = "100"))
    private val walletRepository: WalletRepository = mockk { every { observeActiveWallet() } returns activeWallet }
    private val marketRepository: MarketRepository = mockk { every { observeMarketOverview() } returns prices }
    private val portfolioRepository: PortfolioRepository = mockk {
        every { observePortfolio(any()) } answers {
            val wallet = firstArg<Wallet>()
            flowOf(Portfolio(wallet, BigDecimal(wallet.id * 10), mapOf(Coin.ETH to BigDecimal.ONE), emptyMap(), emptyList(), null))
        }
    }
    private val useCase = ObservePortfolioSummaryUseCase(walletRepository, portfolioRepository, marketRepository)

    @Test
    fun `emits null without a wallet`() = runTest {
        useCase().test {
            assertNull(awaitItem())
        }
    }

    @Test
    fun `values the active wallet and follows price and wallet changes`() = runTest {
        activeWallet.value = wallet(id = 1)

        useCase().test {
            assertEquals(BigDecimal("110.00"), awaitItem()?.totalUsd)

            prices.value = overview(price = "200")
            assertEquals(BigDecimal("210.00"), awaitItem()?.totalUsd)

            activeWallet.value = wallet(id = 2)
            assertEquals(BigDecimal("220.00"), awaitItem()?.totalUsd)
        }
    }

    private fun wallet(id: Long) = Wallet(id, WalletType.DEMO, null, BigDecimal.ZERO, Instant.EPOCH)

    private fun overview(price: String) = MarketOverview(
        coins = listOf(MarketCoin(Coin.ETH, BigDecimal(price), BigDecimal.ZERO, emptyList(), Instant.EPOCH)),
        isLive = true,
        lastUpdated = null,
    )
}
