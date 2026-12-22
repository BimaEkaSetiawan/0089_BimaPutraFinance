package com.example.bimaputrafinance.ui.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.repository.LaporanRepository
import com.example.bimaputrafinance.model.LaporanResponse
import com.example.bimaputrafinance.model.TransaksiLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class LaporanUiState(
    val tanggalMulai: LocalDate = LocalDate.now().withDayOfMonth(1), // Default awal bulan ini
    val tanggalAkhir: LocalDate = LocalDate.now(), // Default hari ini
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val data: LaporanResponse? = null
)

class LaporanViewModel(private val repository: LaporanRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    init {
        fetchLaporan()
    }

    fun updateTanggal(mulai: LocalDate? = null, akhir: LocalDate? = null) {
        val newMulai = mulai ?: _uiState.value.tanggalMulai
        val newAkhir = akhir ?: _uiState.value.tanggalAkhir

        if (newAkhir.isBefore(newMulai)) {
            _uiState.update { it.copy(errorMessage = "Tanggal akhir tidak boleh sebelum tanggal mulai") }
            return
        }

        _uiState.update { 
            it.copy(
                tanggalMulai = newMulai, 
                tanggalAkhir = newAkhir, 
                errorMessage = null 
            ) 
        }
        fetchLaporan()
    }

    private fun fetchLaporan() {
        val state = _uiState.value
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getLaporan(
                mulai = state.tanggalMulai.format(formatter),
                akhir = state.tanggalAkhir.format(formatter)
            )
            result.onSuccess { res ->
                _uiState.update { it.copy(isLoading = false, data = res) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    // Dipanggil sinkronus oleh coroutine di UI layer saat ekspor CSV
    suspend fun fetchTransaksiLaporanSync(): List<TransaksiLaporan>? {
        val state = _uiState.value
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val result = repository.getTransaksiLaporan(
            mulai = state.tanggalMulai.format(formatter),
            akhir = state.tanggalAkhir.format(formatter)
        )
        return result.getOrNull()
    }
}
