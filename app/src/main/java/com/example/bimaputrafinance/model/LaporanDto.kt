package com.example.bimaputrafinance.model

import kotlinx.serialization.Serializable

@Serializable
data class PengeluaranKategori(
    val kategori: String,
    val total: Long
)

@Serializable
data class StokAkhir(
    val produkId: String,
    val nama: String,
    val stok: Double
)

@Serializable
data class LaporanResponse(
    val penjualan: Long,
    val hpp: Long,
    val labaKotor: Long,
    val pengeluaranTotal: Long,
    val pengeluaranPerKategori: List<PengeluaranKategori> = emptyList(),
    val labaBersih: Long,
    val stokAkhir: List<StokAkhir> = emptyList(),
    val piutang: Long,
    val utang: Long,
    val catatan: String? = null
)

@Serializable
data class TransaksiLaporan(
    val tanggal: String,
    val jenis: String,
    val pihak: String,
    val produk: String,
    val jumlah: Double,
    val harga: Long,
    val total: Long,
    val statusBayar: String
)
