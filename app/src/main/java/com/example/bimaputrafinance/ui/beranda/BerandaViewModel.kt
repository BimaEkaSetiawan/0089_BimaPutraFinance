package com.example.bimaputrafinance.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.StokItem
import com.example.bimaputrafinance.data.repository.StokRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BerandaUiState(
    val stokTotal: Double = 0.0,
    val stokItems: List<StokItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BerandaViewModel(private val stokRepo: StokRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    fun fetchStok() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = stokRepo.getStok()
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        stokTotal = data.total,
                        stokItems = data.items
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }
}
