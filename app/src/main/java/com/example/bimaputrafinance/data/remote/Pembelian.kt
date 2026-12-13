package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class Pembelian(
    val id: String = "",
    val tanggal: String,
    val petaniId: String,
    val petaniNama: String = "",
    val produkId: String,
    val produkNama: String = "",
    val jumlah: Double,
    val harga: Long,
    val total: Long = 0L,
    val statusBayar: String, // "LUNAS" atau "BELUM_LUNAS"
    val fotoNota: String? = null
)
