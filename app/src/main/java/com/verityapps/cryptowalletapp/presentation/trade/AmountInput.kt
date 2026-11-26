package com.verityapps.cryptowalletapp.presentation.trade

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface KeypadKey {
    data class Digit(val value: Int) : KeypadKey {
        init {
            require(value in 0..9)
        }
    }

    data object DecimalPoint : KeypadKey
    data object Backspace : KeypadKey
}

/**
 * Applies a keypad press to the typed text. Keeps it a valid plain number: one decimal point,
 * no leading zeros, at most [maxDecimals] decimals and [maxIntegerDigits] whole digits.
 */
fun applyKey(input: String, key: KeypadKey, maxDecimals: Int, maxIntegerDigits: Int = 9): String = when (key) {
    KeypadKey.Backspace -> input.dropLast(1)
    KeypadKey.DecimalPoint -> when {
        maxDecimals == 0 || '.' in input -> input
        input.isEmpty() -> "0."
        else -> "$input."
    }
    is KeypadKey.Digit -> {
        val digit = key.value.toString()
        val dot = input.indexOf('.')
        when {
            dot >= 0 && input.length - dot - 1 >= maxDecimals -> input
            dot < 0 && input == "0" -> digit
            dot < 0 && input.length >= maxIntegerDigits -> input
            else -> input + digit
        }
    }
}

/** Adds thousands separators to the whole part while keeping what was typed after the point. */
fun formatTypedAmount(input: String): String {
    val text = input.ifEmpty { "0" }
    val dot = text.indexOf('.')
    val whole = if (dot >= 0) text.substring(0, dot) else text
    val grouped = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).format(whole.ifEmpty { "0" }.toBigInteger())
    return if (dot >= 0) grouped + text.substring(dot) else grouped
}
