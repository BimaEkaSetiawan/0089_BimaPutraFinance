package com.example.bimaputrafinance.ui.pengeluaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Pengeluaran
import com.example.bimaputrafinance.data.repository.PengeluaranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class PengeluaranFormUiState(
    val id: String? = null,
    val tanggal: LocalDate = LocalDate.now(),
    val kategori: String = "",
    val nominal: String = "",
    val keterangan: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class PengeluaranFormViewModel(
    private val repository: PengeluaranRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PengeluaranFormUiState())
    val uiState: StateFlow<PengeluaranFormUiState> = _uiState.asStateFlow()

    fun loadPengeluaran(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPengeluaranById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        tanggal = LocalDate.parse(data.tanggal),
                        kategori = data.kategori,
                        nominal = data.nominal.toString(),
                        keterangan = data.keterangan
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateField(field: String, value: Any) {
        _uiState.update { state ->
            when (field) {
                "tanggal" -> state.copy(tanggal = value as LocalDate)
                "kategori" -> state.copy(kategori = value as String)
                "nominal" -> state.copy(nominal = value as String)
                "keterangan" -> state.copy(keterangan = value as String)
                else -> state
            }
        }
    }

    fun savePengeluaran() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.kategori.isBlank()) errors["kategori"] = "Kategori harus dipilih"
        
        val nominalLong = state.nominal.toLongOrNull()
        if (state.nominal.isBlank() || nominalLong == null || nominalLong <= 0) {
            errors["nominal"] = "Nominal harus lebih dari 0"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val pengeluaran = Pengeluaran(
            id = state.id ?: "",
            tanggal = state.tanggal.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            kategori = state.kategori,
            nominal = nominalLong!!,
            keterangan = state.keterangan
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                repository.createPengeluaran(pengeluaran)
            } else {
                repository.updatePengeluaran(state.id, pengeluaran)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { PengeluaranFormUiState() }
    }
}
