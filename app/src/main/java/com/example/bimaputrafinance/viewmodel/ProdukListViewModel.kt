package com.example.bimaputrafinance.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Produk
import com.example.bimaputrafinance.data.repository.ProdukRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProdukListUiState(
    val produkList: List<Produk> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val produkToDelete: Produk? = null
)

class ProdukListViewModel(private val repository: ProdukRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProdukListUiState())
    val uiState: StateFlow<ProdukListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        fetchProduk()
    }

    fun fetchProduk(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProduk(query)
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, produkList = data) }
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
            fetchProduk(query)
        }
    }

    fun confirmDelete(produk: Produk) {
        _uiState.update { it.copy(produkToDelete = produk) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(produkToDelete = null) }
    }

    fun deleteProduk(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, produkToDelete = null) }
            val result = repository.deleteProduk(id)
            result.onSuccess {
                fetchProduk(_uiState.value.searchQuery)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
