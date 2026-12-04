package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.local.TokenStore
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.ErrorResponse
import com.example.bimaputrafinance.data.remote.LoginRequest
import com.example.bimaputrafinance.data.remote.RegisterRequest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json
import java.net.ConnectException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun login(request: LoginRequest): Result<Unit> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    tokenStore.saveTokens(body.accessToken, body.refreshToken)
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Respons kosong"))
                }
            } else {
                val errorMsg = parseError(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<Unit> {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = parseError(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        tokenStore.clearTokens()
    }

    suspend fun isLoggedIn(): Boolean {
        return !tokenStore.accessToken.firstOrNull().isNullOrEmpty()
    }

    private fun parseError(errorBody: String?): String {
        if (errorBody.isNullOrEmpty()) return "Terjadi kesalahan"
        return try {
            val json = Json { ignoreUnknownKeys = true }
            val error = json.decodeFromString<ErrorResponse>(errorBody)
            error.message
        } catch (e: Exception) {
            "Terjadi kesalahan pada server"
        }
    }
}
