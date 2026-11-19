package com.verityapps.cryptowalletapp.data.repository

import app.cash.turbine.test
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.testutil.FakeFavoriteDao
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesRepositoryImplTest {

    private val dao = FakeFavoriteDao()
    private val clock = Clock.fixed(Instant.ofEpochMilli(42L), ZoneOffset.UTC)

    @Test
    fun `favorites can be added and removed per coin`() = runTest {
        val repository = FavoritesRepositoryImpl(dao, clock, UnconfinedTestDispatcher(testScheduler))

        repository.observeIsFavorite(Coin.BTC).test {
            assertFalse(awaitItem())

            repository.setFavorite(Coin.BTC, favorite = true)
            assertTrue(awaitItem())
            assertEquals(42L, dao.favorites.value.getValue("BTC").addedAtMs)

            repository.setFavorite(Coin.ETH, favorite = true)
            repository.setFavorite(Coin.BTC, favorite = false)
            assertFalse(awaitItem())
        }
    }
}
