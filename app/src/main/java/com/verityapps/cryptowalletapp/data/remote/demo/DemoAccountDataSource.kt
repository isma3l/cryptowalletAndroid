package com.verityapps.cryptowalletapp.data.remote.demo

import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoAccountDto

/** Provides the starting cash and order history used to seed the simulated account. */
interface DemoAccountDataSource {
    suspend fun getDemoAccount(): DemoAccountDto
}
