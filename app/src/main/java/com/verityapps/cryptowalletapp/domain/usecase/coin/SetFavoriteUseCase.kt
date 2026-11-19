package com.verityapps.cryptowalletapp.domain.usecase.coin

import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.repository.FavoritesRepository
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) {
    suspend operator fun invoke(coin: Coin, favorite: Boolean) = favoritesRepository.setFavorite(coin, favorite)
}
