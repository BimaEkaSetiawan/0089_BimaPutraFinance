package com.example.bimaputrafinance.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Produk
import com.example.bimaputrafinance.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProdukFormUiState(
    val id: String? = null,
    val nama: String = "",
    val satuan: String = "kg",
    val hargaBeli: String = "",
    val hargaJual: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class ProdukFormViewModel(private val repository: ProdukRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProdukFormUiState())
    val uiState: StateFlow<ProdukFormUiState> = _uiState.asStateFlow()

    fun loadProduk(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProdukById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        nama = data.nama,
                        satuan = data.satuan ?: "kg",
                        hargaBeli = data.hargaBeli.toString(),
                        hargaJual = data.hargaJual.toString()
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
                "satuan" -> state.copy(satuan = value)
                "hargaBeli" -> state.copy(hargaBeli = value)
                "hargaJual" -> state.copy(hargaJual = value)
                else -> state
            }
        }
    }

    fun saveProduk() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.nama.trim().isBlank()) errors["nama"] = "Nama grade produk tidak boleh kosong"
        
        val hargaBeliLong = state.hargaBeli.toLongOrNull()
        if (state.hargaBeli.isNotBlank() && (hargaBeliLong == null || hargaBeliLong < 0)) {
            errors["hargaBeli"] = "Harga beli harus berupa angka tidak negatif"
        }
        
        val hargaJualLong = state.hargaJual.toLongOrNull()
        if (state.hargaJual.isNotBlank() && (hargaJualLong == null || hargaJualLong < 0)) {
            errors["hargaJual"] = "Harga jual harus berupa angka tidak negatif"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val produk = Produk(
            id = state.id ?: "",
            nama = state.nama.trim(),
            satuan = "kg",
            hargaBeli = hargaBeliLong ?: 0L,
            hargaJual = hargaJualLong ?: 0L,
            stok = 0.0 // Selalu diabaikan oleh backend saat POST/PUT, hanya dari GET
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                repository.createProduk(produk)
            } else {
                repository.updateProduk(state.id, produk)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { ProdukFormUiState() }
    }
}
