package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.data.local.dao.FavoriteDao
import com.verityapps.cryptowalletapp.data.local.entity.FavoriteEntity
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.repository.FavoritesRepository
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FavoritesRepository {

    // Room re-emits on any change to the table, including other coins' favorites.
    override fun observeIsFavorite(coin: Coin): Flow<Boolean> =
        favoriteDao.observeIsFavorite(coin.name)
            .distinctUntilChanged()
            .flowOn(ioDispatcher)

    override suspend fun setFavorite(coin: Coin, favorite: Boolean) = withContext(ioDispatcher) {
        if (favorite) {
            favoriteDao.insert(FavoriteEntity(coin = coin.name, addedAtMs = clock.millis()))
        } else {
            favoriteDao.delete(coin.name)
        }
    }
}
