package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class Pelanggan(
    val id: String = "",
    val nama: String,
    val lokasi: String = "",
    val kontak: String = "",
    val jenis: String = ""
)
