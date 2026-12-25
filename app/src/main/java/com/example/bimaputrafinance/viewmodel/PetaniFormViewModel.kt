package com.example.bimaputrafinance.ui.petani

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Petani
import com.example.bimaputrafinance.data.repository.PetaniRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PetaniFormUiState(
    val id: String? = null,
    val nama: String = "",
    val alamat: String = "",
    val noHp: String = "",
    val catatan: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class PetaniFormViewModel(private val repository: PetaniRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PetaniFormUiState())
    val uiState: StateFlow<PetaniFormUiState> = _uiState.asStateFlow()

    fun loadPetani(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPetaniById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        nama = data.nama,
                        alamat = data.alamat ?: "",
                        noHp = data.noHp ?: "",
                        catatan = data.catatan ?: ""
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateField(field: String, value: String) {
        _uiState.update { state ->
            when (field) {
                "nama" -> state.copy(nama = value)
                "alamat" -> state.copy(alamat = value)
                "noHp" -> state.copy(noHp = value)
                "catatan" -> state.copy(catatan = value)
                else -> state
            }
        }
    }

    fun savePetani() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.nama.trim().isBlank()) errors["nama"] = "Nama tidak boleh kosong"
        if (state.noHp.isNotBlank()) {
            if (!state.noHp.matches(Regex("^[0-9]{11,12}$"))) {
                errors["noHp"] = "Nomor HP harus berupa angka 11-12 digit"
            }
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val petani = Petani(
            id = state.id ?: "",
            nama = state.nama.trim(),
            alamat = state.alamat,
            noHp = state.noHp,
            catatan = state.catatan
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                repository.createPetani(petani)
            } else {
                repository.updatePetani(state.id, petani)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { PetaniFormUiState() }
    }
}
