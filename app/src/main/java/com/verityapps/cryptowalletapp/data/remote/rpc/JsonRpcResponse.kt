package com.verityapps.cryptowalletapp.data.remote.rpc

import kotlinx.serialization.Serializable

@Serializable
data class JsonRpcResponse<T>(
    val jsonrpc: String,
    val id: Int,
    val result: T? = null,
    val error: JsonRpcError? = null,
) {
    fun resultOrThrow(): T = result ?: throw JsonRpcException(error?.code, error?.message ?: "Empty JSON-RPC result")
}

@Serializable
data class JsonRpcError(
    val code: Int,
    val message: String,
)

class JsonRpcException(val code: Int?, message: String) : Exception(message)
