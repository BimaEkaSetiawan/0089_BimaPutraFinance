package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class Produk(
    val id: String = "",
    val nama: String,
    val satuan: String = "kg",
    val hargaBeli: Long = 0L,
    val hargaJual: Long = 0L,
    val stok: Double = 0.0
)
