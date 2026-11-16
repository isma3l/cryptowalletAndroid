package com.verityapps.cryptowalletapp.domain.usecase.wallet

import com.verityapps.cryptowalletapp.domain.model.AddressError
import javax.inject.Inject

/** Checks the shape of an EVM address: `0x` followed by 40 hex characters. */
class ValidateAddressUseCase @Inject constructor() {

    operator fun invoke(rawAddress: String): AddressError? {
        val address = rawAddress.trim()
        return when {
            address.isEmpty() -> AddressError.EMPTY
            !address.startsWith(PREFIX) -> AddressError.MISSING_PREFIX
            !address.drop(PREFIX.length).all { it in HEX_CHARS } -> AddressError.INVALID_CHARACTERS
            address.length != ADDRESS_LENGTH -> AddressError.WRONG_LENGTH
            else -> null
        }
    }

    private companion object {
        const val PREFIX = "0x"
        const val ADDRESS_LENGTH = 42
        const val HEX_CHARS = "0123456789abcdefABCDEF"
    }
}
