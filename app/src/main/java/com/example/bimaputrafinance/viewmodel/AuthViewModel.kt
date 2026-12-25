package com.example.bimaputrafinance.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.LoginRequest
import com.example.bimaputrafinance.data.remote.RegisterRequest
import com.example.bimaputrafinance.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun resetState() {
        _uiState.update { AuthUiState() }
    }

    fun login(email: String, pass: String) {
        val errors = mutableMapOf<String, String>()
        if (email.isBlank()) errors["email"] = "Email tidak boleh kosong"
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) errors["email"] = "Format email tidak valid"
        if (pass.isBlank()) errors["password"] = "Password tidak boleh kosong"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = repository.login(LoginRequest(email, pass))
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                val errorMsg = if (e is ApiException && e.errorCode == "401") "Email atau password salah" else e.message
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
            }
        }
    }

    fun register(nama: String, email: String, pass: String) {
        val errors = mutableMapOf<String, String>()
        if (nama.isBlank()) errors["nama"] = "Nama tidak boleh kosong"
        if (email.isBlank()) errors["email"] = "Email tidak boleh kosong"
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) errors["email"] = "Format email tidak valid"
        
        if (pass.isBlank()) errors["password"] = "Password tidak boleh kosong"
        else if (pass.length < 8) errors["password"] = "Password minimal 8 karakter"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = repository.register(RegisterRequest(nama, email, pass))
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                val errorMsg = if (e is ApiException && e.errorCode == "403") "Akun Owner sudah terdaftar" else e.message
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
