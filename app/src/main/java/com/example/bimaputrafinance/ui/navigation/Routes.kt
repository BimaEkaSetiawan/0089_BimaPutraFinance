package com.example.bimaputrafinance.ui.navigation

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Register : Routes("register")
    object Beranda : Routes("beranda")
    
    // -- Master Petani --
    object PetaniList : Routes("petani_list")
    object PetaniForm : Routes("petani_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "petani_form?id=$id" else "petani_form"
        }
    }

    // -- Master Pelanggan --
    object PelangganList : Routes("pelanggan_list")
    object PelangganForm : Routes("pelanggan_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "pelanggan_form?id=$id" else "pelanggan_form"
        }
    }

    // -- Master Produk --
    object ProdukList : Routes("produk_list")
    object ProdukForm : Routes("produk_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "produk_form?id=$id" else "produk_form"
        }
    }

    // -- Pembelian --
    object PembelianList : Routes("pembelian_list")
    object PembelianForm : Routes("pembelian_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "pembelian_form?id=$id" else "pembelian_form"
        }
    }

    // -- Penjualan --
    object PenjualanList : Routes("penjualan_list")
    object PenjualanForm : Routes("penjualan_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "penjualan_form?id=$id" else "penjualan_form"
        }
    }

    // -- Pengeluaran --
    object PengeluaranList : Routes("pengeluaran_list")
    object PengeluaranForm : Routes("pengeluaran_form?id={id}") {
        fun createRoute(id: String? = null): String {
            return if (id != null) "pengeluaran_form?id=$id" else "pengeluaran_form"
        }
    }

    // -- Laporan --
    object Laporan : Routes("laporan")
}







