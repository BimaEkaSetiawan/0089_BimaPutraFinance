package com.example.bimaputrafinance

import android.app.Application

class BimaApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
