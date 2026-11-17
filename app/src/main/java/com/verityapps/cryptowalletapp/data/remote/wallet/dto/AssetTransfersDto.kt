package com.verityapps.cryptowalletapp.data.remote.wallet.dto

import kotlinx.serialization.Serializable

/** Result of `alchemy_getAssetTransfers`. */
@Serializable
data class AssetTransfersDto(
    val transfers: List<AssetTransferDto>,
    val pageKey: String? = null,
)

@Serializable
data class AssetTransferDto(
    val uniqueId: String,
    val hash: String,
    val from: String,
    val to: String? = null,
    val asset: String? = null,
    /** "external" for native ETH, "erc20" for tokens. */
    val category: String,
    val rawContract: RawContractDto,
    val metadata: TransferMetadataDto,
)

/** [value] and [decimal] are hex; [address] is null for native ETH. */
@Serializable
data class RawContractDto(
    val value: String? = null,
    val address: String? = null,
    val decimal: String? = null,
)

@Serializable
data class TransferMetadataDto(
    val blockTimestamp: String,
)
