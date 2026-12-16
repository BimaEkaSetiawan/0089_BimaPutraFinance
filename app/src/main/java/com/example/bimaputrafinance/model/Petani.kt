package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class Petani(
    val id: String = "",
    val nama: String,
    val alamat: String = "",
    val noHp: String = "",
    val catatan: String = ""
)
