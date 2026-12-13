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

data class PengeluaranListUiState(
    val pengeluaranList: List<Pengeluaran> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pengeluaranToDelete: Pengeluaran? = null
)

class PengeluaranListViewModel(private val repository: PengeluaranRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PengeluaranListUiState())
    val uiState: StateFlow<PengeluaranListUiState> = _uiState.asStateFlow()

    init {
        fetchPengeluaran()
    }

    fun fetchPengeluaran() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPengeluaran()
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, pengeluaranList = data) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun confirmDelete(pengeluaran: Pengeluaran) {
        _uiState.update { it.copy(pengeluaranToDelete = pengeluaran) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pengeluaranToDelete = null) }
    }

    fun deletePengeluaran(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pengeluaranToDelete = null) }
            val result = repository.deletePengeluaran(id)
            result.onSuccess {
                fetchPengeluaran()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
