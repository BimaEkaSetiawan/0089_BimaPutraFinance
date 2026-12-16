package com.example.bimaputrafinance.ui.pelanggan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.PelangganRepository

class PelangganViewModelFactory(
    private val repository: PelangganRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PelangganListViewModel::class.java)) {
            return PelangganListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(PelangganFormViewModel::class.java)) {
            return PelangganFormViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
