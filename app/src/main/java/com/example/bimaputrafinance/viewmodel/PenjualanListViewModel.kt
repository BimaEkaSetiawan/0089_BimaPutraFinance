package com.example.bimaputrafinance.ui.penjualan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Penjualan
import com.example.bimaputrafinance.data.repository.PenjualanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PenjualanListUiState(
    val penjualanList: List<Penjualan> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val penjualanToDelete: Penjualan? = null
)

class PenjualanListViewModel(private val repository: PenjualanRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PenjualanListUiState())
    val uiState: StateFlow<PenjualanListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        fetchPenjualan()
    }

    fun fetchPenjualan(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPenjualan(query)
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, penjualanList = data) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            fetchPenjualan(query)
        }
    }

    fun confirmDelete(penjualan: Penjualan) {
        _uiState.update { it.copy(penjualanToDelete = penjualan) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(penjualanToDelete = null) }
    }

    fun deletePenjualan(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, penjualanToDelete = null) }
            val result = repository.deletePenjualan(id)
            result.onSuccess {
                fetchPenjualan(_uiState.value.searchQuery)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
