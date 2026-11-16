package com.verityapps.cryptowalletapp.data.remote.demo

import com.verityapps.cryptowalletapp.core.common.di.IoDispatcher
import com.verityapps.cryptowalletapp.data.remote.demo.dto.DemoAccountDto
import com.verityapps.cryptowalletapp.data.remote.fixture.FixtureReader
import com.verityapps.cryptowalletapp.data.remote.fixture.decode
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class FakeDemoAccountDataSource @Inject constructor(
    private val fixtures: FixtureReader,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : DemoAccountDataSource {

    override suspend fun getDemoAccount(): DemoAccountDto = withContext(ioDispatcher) {
        fixtures.decode(json, DEMO_ACCOUNT_FIXTURE)
    }

    companion object {
        const val DEMO_ACCOUNT_FIXTURE = "demo_account.json"
    }
}
