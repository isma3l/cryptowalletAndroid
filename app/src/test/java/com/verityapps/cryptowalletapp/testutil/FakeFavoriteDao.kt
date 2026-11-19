package com.verityapps.cryptowalletapp.testutil

import com.verityapps.cryptowalletapp.data.local.dao.FavoriteDao
import com.verityapps.cryptowalletapp.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeFavoriteDao : FavoriteDao {
    val favorites = MutableStateFlow<Map<String, FavoriteEntity>>(emptyMap())

    override fun observeIsFavorite(coin: String): Flow<Boolean> = favorites.map { coin in it }

    override suspend fun insert(favorite: FavoriteEntity) {
        favorites.update { if (favorite.coin in it) it else it + (favorite.coin to favorite) }
    }

    override suspend fun delete(coin: String) {
        favorites.update { it - coin }
    }
}
