package com.example.bimaputrafinance.ui.pelanggan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Pelanggan
import com.example.bimaputrafinance.data.repository.PelangganRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PelangganListUiState(
    val pelangganList: List<Pelanggan> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pelangganToDelete: Pelanggan? = null
)

class PelangganListViewModel(private val repository: PelangganRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PelangganListUiState())
    val uiState: StateFlow<PelangganListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        fetchPelanggan()
    }

    fun fetchPelanggan(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPelanggan(query)
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, pelangganList = data) }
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
            fetchPelanggan(query)
        }
    }

    fun confirmDelete(pelanggan: Pelanggan) {
        _uiState.update { it.copy(pelangganToDelete = pelanggan) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pelangganToDelete = null) }
    }

    fun deletePelanggan(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pelangganToDelete = null) }
            val result = repository.deletePelanggan(id)
            result.onSuccess {
                fetchPelanggan(_uiState.value.searchQuery)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
