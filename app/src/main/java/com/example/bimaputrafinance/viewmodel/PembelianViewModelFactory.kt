package com.example.bimaputrafinance.ui.pembelian

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.PembelianRepository
import com.example.bimaputrafinance.data.repository.PetaniRepository
import com.example.bimaputrafinance.data.repository.ProdukRepository

class PembelianViewModelFactory(
    private val pembelianRepo: PembelianRepository,
    private val petaniRepo: PetaniRepository? = null,
    private val produkRepo: ProdukRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PembelianListViewModel::class.java)) {
            return PembelianListViewModel(pembelianRepo) as T
        }
        if (modelClass.isAssignableFrom(PembelianFormViewModel::class.java)) {
            requireNotNull(petaniRepo) { "PetaniRepository is required for PembelianFormViewModel" }
            requireNotNull(produkRepo) { "ProdukRepository is required for PembelianFormViewModel" }
            return PembelianFormViewModel(pembelianRepo, petaniRepo, produkRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
