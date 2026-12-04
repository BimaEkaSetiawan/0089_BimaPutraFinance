package com.example.bimaputrafinance.ui.petani

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Petani
import com.example.bimaputrafinance.data.repository.PetaniRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PetaniListUiState(
    val petaniList: List<Petani> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val petaniToDelete: Petani? = null
)

class PetaniListViewModel(private val repository: PetaniRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PetaniListUiState())
    val uiState: StateFlow<PetaniListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        fetchPetani()
    }

    fun fetchPetani(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getPetani(query)
            result.onSuccess { data ->
                _uiState.update { it.copy(isLoading = false, petaniList = data) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300) // Debounce 300ms
            fetchPetani(query)
        }
    }

    fun confirmDelete(petani: Petani) {
        _uiState.update { it.copy(petaniToDelete = petani) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(petaniToDelete = null) }
    }

    fun deletePetani(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, petaniToDelete = null) }
            val result = repository.deletePetani(id)
            result.onSuccess {
                fetchPetani(_uiState.value.searchQuery)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
}
