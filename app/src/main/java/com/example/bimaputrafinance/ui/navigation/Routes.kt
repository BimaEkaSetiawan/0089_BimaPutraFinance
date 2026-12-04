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
}



