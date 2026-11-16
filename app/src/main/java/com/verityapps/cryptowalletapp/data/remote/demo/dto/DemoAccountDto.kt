package com.verityapps.cryptowalletapp.data.remote.demo.dto

import kotlinx.serialization.Serializable

@Serializable
data class DemoAccountDto(
    val startingCashUsd: String,
    val orders: List<DemoOrderDto>,
)

/** A past simulated order; [minutesAgo] keeps the seed history relative to the moment it's created. */
@Serializable
data class DemoOrderDto(
    val coin: String,
    val side: String,
    val amount: String,
    val price: String,
    val minutesAgo: Long,
)
