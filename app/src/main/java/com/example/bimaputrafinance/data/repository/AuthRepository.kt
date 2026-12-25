package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.local.TokenStore
import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.LoginRequest
import com.example.bimaputrafinance.data.remote.RegisterRequest
import com.example.bimaputrafinance.data.remote.parseError
import kotlinx.coroutines.flow.firstOrNull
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
                Result.failure(response.parseError())
            }
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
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
                Result.failure(response.parseError())
            }
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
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
}
