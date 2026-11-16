package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.WalletEntity
import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoOrderDto
import com.verityapps.cryptowalletapp.domain.model.WalletType
import java.math.BigDecimal
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WalletMapperTest {

    @Test
    fun `wallet entity maps to domain`() {
        val wallet = WalletEntity(7, "DEMO", null, BigDecimal("10000.00"), 1_000L, 2_000L).toDomain()

        assertEquals(7L, wallet.id)
        assertEquals(WalletType.DEMO, wallet.type)
        assertEquals(BigDecimal("10000.00"), wallet.startingCashUsd)
        assertEquals(Instant.ofEpochMilli(1_000L), wallet.createdAt)
        assertTrue(wallet.canTrade)
    }

    @Test
    fun `demo order gets fee, total and an absolute timestamp`() {
        val now = 10_000_000L
        val order = DemoOrderDto("BTC", "BUY", "0.05", "65896.20", minutesAgo = 35).toEntity(walletId = 3, nowMs = now)

        assertEquals(3L, order.walletId)
        assertEquals("BTC", order.coin)
        assertEquals("BUY", order.side)
        assertEquals(BigDecimal("3.29"), order.feeUsd)
        assertEquals(BigDecimal("3298.10"), order.totalUsd)
        assertEquals(now - 35 * 60_000L, order.executedAtMs)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unknown coin in seed data fails instead of being dropped`() {
        DemoOrderDto("DOGE", "BUY", "1", "1", 0).toEntity(walletId = 1, nowMs = 0)
    }
}
