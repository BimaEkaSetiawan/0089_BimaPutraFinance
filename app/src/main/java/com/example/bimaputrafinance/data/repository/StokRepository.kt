package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.StokResponse
import com.example.bimaputrafinance.data.remote.parseError
import java.net.ConnectException

class StokRepository(private val apiService: ApiService) {
    suspend fun getStok(): Result<StokResponse> {
        return try {
            val response = apiService.getStok()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(response.parseError())
            }
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
