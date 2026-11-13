package com.verityapps.cryptowalletapp.data.remote.fixture

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.serialization.json.Json

/** Reads raw JSON fixtures; an interface so tests can serve them from memory. */
fun interface FixtureReader {
    fun read(fileName: String): String
}

inline fun <reified T> FixtureReader.decode(json: Json, fileName: String): T =
    json.decodeFromString(read(fileName))

class AssetFixtureReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : FixtureReader {
    override fun read(fileName: String): String =
        context.assets.open("fixtures/$fileName").bufferedReader().use { it.readText() }
}
