package com.example.bimaputrafinance.ui.petani

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bimaputrafinance.data.repository.PetaniRepository

class PetaniViewModelFactory(
    private val repository: PetaniRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PetaniListViewModel::class.java)) {
            return PetaniListViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(PetaniFormViewModel::class.java)) {
            return PetaniFormViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
