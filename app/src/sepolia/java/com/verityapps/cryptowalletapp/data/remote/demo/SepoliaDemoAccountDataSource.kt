package com.verityapps.cryptowalletapp.data.remote.demo

import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoAccountDto
import javax.inject.Inject

class SepoliaDemoAccountDataSource @Inject constructor() : DemoAccountDataSource {

    override suspend fun getDemoAccount(): DemoAccountDto = TODO("not implemented yet")
}
