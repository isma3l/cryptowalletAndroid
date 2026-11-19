package com.verityapps.cryptowalletapp.domain.repository

import com.verityapps.cryptowalletapp.domain.model.Coin
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeIsFavorite(coin: Coin): Flow<Boolean>

    suspend fun setFavorite(coin: Coin, favorite: Boolean)
}
