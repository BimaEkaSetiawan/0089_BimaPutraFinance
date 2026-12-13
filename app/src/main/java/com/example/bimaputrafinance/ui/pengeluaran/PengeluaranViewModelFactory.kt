package com.example.bimaputrafinance.ui.pengeluaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.PengeluaranRepository

class PengeluaranViewModelFactory(
    private val repository: PengeluaranRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PengeluaranListViewModel::class.java)) {
            return PengeluaranListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(PengeluaranFormViewModel::class.java)) {
            return PengeluaranFormViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
