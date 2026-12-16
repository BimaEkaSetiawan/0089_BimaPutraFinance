package com.example.bimaputrafinance.ui.penjualan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.PelangganRepository
import com.example.bimaputrafinance.data.repository.PenjualanRepository
import com.example.bimaputrafinance.data.repository.ProdukRepository

class PenjualanViewModelFactory(
    private val penjualanRepo: PenjualanRepository,
    private val pelangganRepo: PelangganRepository? = null,
    private val produkRepo: ProdukRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PenjualanListViewModel::class.java)) {
            return PenjualanListViewModel(penjualanRepo) as T
        }
        if (modelClass.isAssignableFrom(PenjualanFormViewModel::class.java)) {
            requireNotNull(pelangganRepo) { "PelangganRepository is required for PenjualanFormViewModel" }
            requireNotNull(produkRepo) { "ProdukRepository is required for PenjualanFormViewModel" }
            return PenjualanFormViewModel(penjualanRepo, pelangganRepo, produkRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
