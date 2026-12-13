package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.StokResponse
import java.net.ConnectException

class StokRepository(private val apiService: ApiService) {
    suspend fun getStok(): Result<StokResponse> {
        return try {
            val response = apiService.getStok()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengambil data stok"))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
