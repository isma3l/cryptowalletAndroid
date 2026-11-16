package com.verityapps.cryptowalletapp.domain.usecase.wallet

import com.verityapps.cryptowalletapp.domain.model.AddressError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidateAddressUseCaseTest {

    private val validate = ValidateAddressUseCase()

    @Test
    fun `accepts 0x followed by 40 hex characters in any case`() {
        assertNull(validate("0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"))
        assertNull(validate("0x4F3A9C21B7E0D5A6F8C3E2B1A0D9C8B7A6F59C21"))
    }

    @Test
    fun `ignores surrounding whitespace`() {
        assertNull(validate("  0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21\n"))
    }

    @Test
    fun `rejects blank input`() {
        assertEquals(AddressError.EMPTY, validate(""))
        assertEquals(AddressError.EMPTY, validate("   "))
    }

    @Test
    fun `rejects addresses without the 0x prefix`() {
        assertEquals(AddressError.MISSING_PREFIX, validate("4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"))
        assertEquals(AddressError.MISSING_PREFIX, validate("0X4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"))
    }

    @Test
    fun `rejects non hex characters`() {
        assertEquals(AddressError.INVALID_CHARACTERS, validate("0xZZ3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21"))
        assertEquals(AddressError.INVALID_CHARACTERS, validate("0x4f3a 9c21"))
    }

    @Test
    fun `rejects the wrong length`() {
        assertEquals(AddressError.WRONG_LENGTH, validate("0x4f3a"))
        assertEquals(AddressError.WRONG_LENGTH, validate("0x4f3a9c21b7e0d5a6f8c3e2b1a0d9c8b7a6f59c21a"))
    }
}
