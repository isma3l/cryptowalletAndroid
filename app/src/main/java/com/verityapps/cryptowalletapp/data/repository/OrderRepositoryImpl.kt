package com.verityapps.cryptowalletapp.data.repository

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.core.common.result.suspendRunCatching
import com.verityapps.cryptowalletapp.data.local.dao.PortfolioDao
import com.verityapps.cryptowalletapp.data.local.entity.OrderEntity
import com.verityapps.cryptowalletapp.data.mapper.toDomain
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.Order
import com.verityapps.cryptowalletapp.domain.model.OrderQuote
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.repository.OrderRepository
import java.math.BigDecimal
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val portfolioDao: PortfolioDao,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : OrderRepository {

    override suspend fun placeOrder(
        walletId: Long,
        coin: Coin,
        side: OrderSide,
        amount: BigDecimal,
        priceUsd: BigDecimal,
        quote: OrderQuote,
    ): Result<Order> = suspendRunCatching {
        withContext(ioDispatcher) {
            val entity = OrderEntity(
                walletId = walletId,
                coin = coin.name,
                side = side.name,
                amount = amount,
                priceUsd = priceUsd,
                feeUsd = quote.feeUsd,
                totalUsd = quote.totalUsd,
                executedAtMs = clock.millis(),
            )
            entity.copy(id = portfolioDao.insertOrder(entity)).toDomain()
        }
    }
}
