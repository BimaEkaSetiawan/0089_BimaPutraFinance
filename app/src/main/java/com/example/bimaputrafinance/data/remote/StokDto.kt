package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class StokItem(
    val produkId: String,
    val nama: String,
    val stok: Double
)

@Serializable
data class StokResponse(
    val total: Double,
    val items: List<StokItem>
)
