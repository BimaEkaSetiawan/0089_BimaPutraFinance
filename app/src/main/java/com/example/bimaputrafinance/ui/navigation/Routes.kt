package com.example.bimaputrafinance.ui.navigation

sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Beranda : Routes("beranda")
}
