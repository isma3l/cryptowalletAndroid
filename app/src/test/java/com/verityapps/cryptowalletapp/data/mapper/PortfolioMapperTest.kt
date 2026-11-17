package com.verityapps.cryptowalletapp.data.mapper

import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.remote.wallet.SEPOLIA_USDC_CONTRACT
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.AssetTransferDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.RawContractDto
import com.verityapps.cryptowalletapp.data.remote.wallet.dto.TransferMetadataDto
import com.verityapps.cryptowalletapp.domain.model.ActivityType
import com.verityapps.cryptowalletapp.domain.model.Coin
import java.math.BigDecimal
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PortfolioMapperTest {

    @Test
    fun `incoming native transfer becomes an ETH receive`() {
        val entity = transfer(from = OTHER, to = WALLET, category = "external", value = "0x6f05b59d3b20000", decimal = "0x12")
            .toEntity(walletId = 1, walletAddress = WALLET)

        assertEquals("ETH", entity?.coin)
        assertEquals("RECEIVE", entity?.direction)
        assertEquals(BigDecimal("0.5"), entity?.amount)
        assertEquals(Instant.parse("2026-10-28T09:14:36Z").toEpochMilli(), entity?.timestampMs)
    }

    @Test
    fun `outgoing transfer is detected regardless of address case`() {
        val entity = transfer(from = WALLET.uppercase().replace("0X", "0x"), to = OTHER, category = "external", value = "0x1", decimal = "0x12")
            .toEntity(walletId = 1, walletAddress = WALLET)

        assertEquals("SEND", entity?.direction)
    }

    @Test
    fun `USDC transfer uses 6 decimals`() {
        val entity = transfer(
            from = OTHER,
            to = WALLET,
            category = "erc20",
            value = "0xeee53a0",
            decimal = "0x6",
            contract = SEPOLIA_USDC_CONTRACT.uppercase().replace("0X", "0x"),
        ).toEntity(walletId = 1, walletAddress = WALLET)

        assertEquals("USDC", entity?.coin)
        assertEquals(BigDecimal("250.5"), entity?.amount)
    }

    @Test
    fun `untracked tokens and NFTs are skipped`() {
        assertNull(transfer(OTHER, WALLET, "erc20", "0x1", "0x12", contract = OTHER).toEntity(1, WALLET))
        assertNull(transfer(OTHER, WALLET, "erc721", "0x1", "0x0", contract = OTHER).toEntity(1, WALLET))
        assertNull(transfer(OTHER, WALLET, "external", null, "0x12").toEntity(1, WALLET))
    }

    @Test
    fun `orders become buy and sell activity with their cash total`() {
        val order = OrderEntity(5, 1, "BTC", "SELL", BigDecimal("0.1"), BigDecimal("63900"), BigDecimal("6.39"), BigDecimal("6383.61"), 1_000L)
            .toDomain()
        val activity = order.toActivity()

        assertEquals("order-5", activity.id)
        assertEquals(ActivityType.SELL, activity.type)
        assertEquals(Coin.BTC, activity.coin)
        assertEquals(BigDecimal("6383.61"), activity.valueUsd)
    }

    private fun transfer(
        from: String,
        to: String,
        category: String,
        value: String?,
        decimal: String,
        contract: String? = null,
    ) = AssetTransferDto(
        uniqueId = "id",
        hash = "0xhash",
        from = from,
        to = to,
        asset = null,
        category = category,
        rawContract = RawContractDto(value = value, address = contract, decimal = decimal),
        metadata = TransferMetadataDto("2026-10-28T09:14:36.000Z"),
    )

    private companion object {
        const val WALLET = "0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"
        const val OTHER = "0x9f2b8e3a4c1d5e6f708192a3b4c5d6e7f8091a2b"
    }
}
