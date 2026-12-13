package com.example.bimaputrafinance.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.StokRepository

class BerandaViewModelFactory(
    private val stokRepo: StokRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BerandaViewModel::class.java)) {
            return BerandaViewModel(stokRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
