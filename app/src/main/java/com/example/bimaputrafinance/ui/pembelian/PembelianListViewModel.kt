package com.example.bimaputrafinance.ui.pembelian

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Pembelian
import com.example.bimaputrafinance.data.repository.PembelianRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PembelianListUiState(
    val pembelianList: List<Pembelian> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pembelianToDelete: Pembelian? = null
)

class PembelianListViewModel(private val repository: PembelianRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PembelianListUiState())
    val uiState: StateFlow<PembelianListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        fetchPembelian()
    }

    fun fetchPembelian(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPembelian(query)
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, pembelianList = data) }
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
            fetchPembelian(query)
        }
    }

    fun confirmDelete(pembelian: Pembelian) {
        _uiState.update { it.copy(pembelianToDelete = pembelian) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pembelianToDelete = null) }
    }

    fun deletePembelian(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pembelianToDelete = null) }
            val result = repository.deletePembelian(id)
            result.onSuccess {
                fetchPembelian(_uiState.value.searchQuery)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
