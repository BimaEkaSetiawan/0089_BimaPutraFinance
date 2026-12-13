package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class Pengeluaran(
    val id: String = "",
    val tanggal: String,
    val kategori: String, // "ANGKUT", "KEMASAN", "UPAH", "LAINNYA"
    val nominal: Long,
    val keterangan: String = ""
)
