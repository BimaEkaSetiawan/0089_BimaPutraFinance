package com.example.bimaputrafinance.ui.pelanggan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Pelanggan
import com.example.bimaputrafinance.data.repository.PelangganRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PelangganFormUiState(
    val id: String? = null,
    val nama: String = "",
    val lokasi: String = "",
    val kontak: String = "",
    val jenis: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class PelangganFormViewModel(private val repository: PelangganRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PelangganFormUiState())
    val uiState: StateFlow<PelangganFormUiState> = _uiState.asStateFlow()

    fun loadPelanggan(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPelangganById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        nama = data.nama,
                        lokasi = data.lokasi ?: "",
                        kontak = data.kontak ?: "",
                        jenis = data.jenis ?: ""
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
                "lokasi" -> state.copy(lokasi = value)
                "kontak" -> state.copy(kontak = value)
                "jenis" -> state.copy(jenis = value)
                else -> state
            }
        }
    }

    fun savePelanggan() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.nama.trim().isBlank()) errors["nama"] = "Nama tidak boleh kosong"
        if (state.kontak.isNotBlank()) {
            if (!state.kontak.matches(Regex("^[0-9]{11,12}$"))) {
                errors["kontak"] = "Kontak harus berupa angka 11-12 digit"
            }
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val pelanggan = Pelanggan(
            id = state.id ?: "",
            nama = state.nama.trim(),
            lokasi = state.lokasi,
            kontak = state.kontak,
            jenis = state.jenis
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                repository.createPelanggan(pelanggan)
            } else {
                repository.updatePelanggan(state.id, pelanggan)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { PelangganFormUiState() }
    }
}
