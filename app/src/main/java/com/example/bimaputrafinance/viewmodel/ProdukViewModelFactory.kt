package com.example.bimaputrafinance.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.ProdukRepository

class ProdukViewModelFactory(
    private val repository: ProdukRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProdukListViewModel::class.java)) {
            return ProdukListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(ProdukFormViewModel::class.java)) {
            return ProdukFormViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
