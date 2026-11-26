package com.verityapps.cryptowalletapp.presentation.trade

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verityapps.cryptowalletapp.core.common.format.formatCryptoFixed
import com.verityapps.cryptowalletapp.core.common.format.formatUsd
import com.verityapps.cryptowalletapp.domain.model.Coin
import com.verityapps.cryptowalletapp.domain.model.MarketOverview
import com.verityapps.cryptowalletapp.domain.model.OrderError
import com.verityapps.cryptowalletapp.domain.model.OrderPricing
import com.verityapps.cryptowalletapp.domain.model.OrderSide
import com.verityapps.cryptowalletapp.domain.model.OrderValidator
import com.verityapps.cryptowalletapp.domain.model.PortfolioSummary
import com.verityapps.cryptowalletapp.domain.model.TradeCalculator
import com.verityapps.cryptowalletapp.domain.model.tradeDecimals
import com.verityapps.cryptowalletapp.domain.usecase.market.ObserveMarketOverviewUseCase
import com.verityapps.cryptowalletapp.domain.usecase.portfolio.ObservePortfolioSummaryUseCase
import com.verityapps.cryptowalletapp.domain.usecase.trade.PlaceOrderResult
import com.verityapps.cryptowalletapp.domain.usecase.trade.PlaceOrderUseCase
import com.verityapps.cryptowalletapp.presentation.navigation.TradeRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TradeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observePortfolioSummary: ObservePortfolioSummaryUseCase,
    observeMarketOverview: ObserveMarketOverviewUseCase,
    private val placeOrder: PlaceOrderUseCase,
) : ViewModel() {

    /** What the user has entered; everything else on screen is derived from it and live data. */
    private data class Input(
        val side: OrderSide,
        val coin: Coin,
        val text: String = "",
        val unit: InputUnit = InputUnit.USD,
        /** Set by the 25/50/75/Max shortcuts, which pick an exact crypto amount. */
        val presetAmount: BigDecimal? = null,
        val rejection: OrderError? = null,
        val isSubmitting: Boolean = false,
    )

    /** The order that the current screen state describes. */
    private data class Draft(
        val amount: BigDecimal,
        val price: BigDecimal?,
        val cash: BigDecimal,
        val holding: BigDecimal,
        val isTradable: Boolean,
    )

    private val input = MutableStateFlow(
        Input(
            side = OrderSide.valueOf(requireNotNull(savedStateHandle.get<String>(TradeRoute.ARG_SIDE))),
            coin = savedStateHandle.get<String>(TradeRoute.ARG_COIN)?.let(Coin::valueOf) ?: Coin.BTC,
        ),
    )

    private val _effects = Channel<TradeUiEffect>(Channel.BUFFERED)
    val effects: Flow<TradeUiEffect> = _effects.receiveAsFlow()

    private val latestDraft = MutableStateFlow<Draft?>(null)

    val uiState: StateFlow<TradeUiState> =
        combine(input, observePortfolioSummary(), observeMarketOverview()) { input, summary, overview ->
            val draft = draft(input, summary, overview)
            latestDraft.value = draft
            toUiState(input, draft)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = TradeUiState(side = input.value.side, coin = input.value.coin),
        )

    fun onEvent(event: TradeUiEvent) {
        when (event) {
            is TradeUiEvent.SideSelected -> input.update { Input(side = event.side, coin = it.coin, unit = it.unit) }
            is TradeUiEvent.CoinSelected -> input.update { Input(side = it.side, coin = event.coin, unit = it.unit) }
            is TradeUiEvent.KeyPressed -> input.update {
                val start = if (it.presetAmount != null) "" else it.text
                val maxDecimals = if (it.unit == InputUnit.USD) USD_DECIMALS else it.coin.tradeDecimals
                it.copy(text = applyKey(start, event.key, maxDecimals), presetAmount = null, rejection = null)
            }
            is TradeUiEvent.FractionSelected -> selectFraction(event.percent)
            TradeUiEvent.UnitToggled -> toggleUnit()
            TradeUiEvent.ConfirmClicked -> confirm()
        }
    }

    private fun selectFraction(percent: Int) {
        val draft = latestDraft.value ?: return
        val price = draft.price ?: return
        val current = input.value
        val amount = TradeCalculator.amountForFraction(
            side = current.side,
            fraction = BigDecimal(percent).movePointLeft(2),
            cashUsd = draft.cash,
            holding = draft.holding,
            priceUsd = price,
            coin = current.coin,
        )
        input.update { it.copy(text = "", presetAmount = amount, rejection = null) }
    }

    /** Carries the current order over to the other unit so switching doesn't lose it. */
    private fun toggleUnit() {
        val draft = latestDraft.value
        input.update { current ->
            val newUnit = if (current.unit == InputUnit.USD) InputUnit.COIN else InputUnit.USD
            val price = draft?.price
            val text = when {
                draft == null || price == null || draft.amount.signum() == 0 -> ""
                newUnit == InputUnit.COIN -> draft.amount.stripTrailingZeros().toPlainString()
                else -> OrderPricing.quote(current.side, draft.amount, price).totalUsd.toPlainString()
            }
            current.copy(unit = newUnit, text = text, presetAmount = null, rejection = null)
        }
    }

    private fun confirm() {
        val draft = latestDraft.value ?: return
        val current = input.value
        if (current.isSubmitting || !uiState.value.canConfirm) return
        input.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = placeOrder(current.side, current.coin, draft.amount)) {
                is PlaceOrderResult.Placed -> _effects.send(TradeUiEffect.OrderPlaced)
                is PlaceOrderResult.Rejected -> input.update { it.copy(isSubmitting = false, rejection = result.error) }
                is PlaceOrderResult.Failed -> {
                    input.update { it.copy(isSubmitting = false) }
                    _effects.send(TradeUiEffect.ShowFailure)
                }
            }
        }
    }

    private fun draft(input: Input, summary: PortfolioSummary?, overview: MarketOverview): Draft {
        val price = overview.coins.firstOrNull { it.coin == input.coin }?.priceUsd
        val amount = when {
            input.presetAmount != null -> input.presetAmount
            price == null -> BigDecimal.ZERO
            input.unit == InputUnit.USD -> {
                val usd = input.text.toBigDecimalOrNull() ?: BigDecimal.ZERO
                TradeCalculator.amountForUsd(input.side, usd, price, input.coin)
            }
            else -> (input.text.toBigDecimalOrNull() ?: BigDecimal.ZERO)
                .setScale(input.coin.tradeDecimals, RoundingMode.DOWN)
        }
        return Draft(
            amount = amount,
            price = price,
            cash = summary?.cashUsd ?: BigDecimal.ZERO,
            holding = summary?.assets?.firstOrNull { it.coin == input.coin }?.amount ?: BigDecimal.ZERO,
            isTradable = summary?.wallet?.canTrade == true,
        )
    }

    private fun toUiState(input: Input, draft: Draft): TradeUiState {
        val coin = input.coin
        val price = draft.price
        val quote = price?.let { OrderPricing.quote(input.side, draft.amount, it) }
        val validation = quote?.let { OrderValidator.validate(input.side, draft.amount, it, draft.cash, draft.holding) }
        // An empty amount is not worth an error message; it just keeps the button disabled.
        val hasTyped = input.text.isNotEmpty() || input.presetAmount != null
        val error = input.rejection ?: validation?.takeIf { hasTyped && it != OrderError.EMPTY }
            ?: OrderError.NOT_TRADABLE.takeIf { !draft.isTradable }
        val cryptoAmount = formatCryptoFixed(draft.amount, coin.symbol, coin.displayDecimals())

        val amount = when (input.unit) {
            InputUnit.USD -> if (input.presetAmount != null && quote != null) {
                formatUsd(quote.totalUsd)
            } else {
                "$" + formatTypedAmount(input.text)
            }
            InputUnit.COIN -> {
                val typed = if (input.presetAmount != null) draft.amount.stripTrailingZeros().toPlainString() else input.text
                "${formatTypedAmount(typed)} ${coin.symbol}"
            }
        }
        return TradeUiState(
            side = input.side,
            coin = coin,
            inputUnit = input.unit,
            amount = amount,
            equivalent = when {
                quote == null -> null
                input.unit == InputUnit.USD -> cryptoAmount
                else -> formatUsd(quote.totalUsd)
            },
            available = when (input.side) {
                OrderSide.BUY -> formatUsd(draft.cash)
                OrderSide.SELL -> formatCryptoFixed(draft.holding, coin.symbol, coin.displayDecimals())
            },
            price = price?.let(::formatUsd),
            fee = quote?.let { formatUsd(it.feeUsd) },
            orderAmount = cryptoAmount,
            error = error,
            isTradable = draft.isTradable,
            isSubmitting = input.isSubmitting,
            canConfirm = draft.isTradable && validation == null && !input.isSubmitting,
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val USD_DECIMALS = 2
    }
}

/** Decimals shown on screen: enough to see small BTC buys, without 18 ETH decimals. */
fun Coin.displayDecimals(): Int = when (this) {
    Coin.BTC, Coin.ETH -> 6
    Coin.USDC -> 2
}
