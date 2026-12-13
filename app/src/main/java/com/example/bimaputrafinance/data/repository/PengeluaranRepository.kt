package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.ErrorResponse
import com.example.bimaputrafinance.data.remote.Pengeluaran
import kotlinx.serialization.json.Json
import java.net.ConnectException

class PengeluaranRepository(private val apiService: ApiService) {

    suspend fun getPengeluaran(): Result<List<Pengeluaran>> {
        return try {
            val response = apiService.getPengeluaran()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPengeluaranById(id: String): Result<Pengeluaran> {
        return try {
            val response = apiService.getPengeluaranById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPengeluaran(pengeluaran: Pengeluaran): Result<Unit> {
        return try {
            val response = apiService.createPengeluaran(pengeluaran)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePengeluaran(id: String, pengeluaran: Pengeluaran): Result<Unit> {
        return try {
            val response = apiService.updatePengeluaran(id, pengeluaran)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePengeluaran(id: String): Result<Unit> {
        return try {
            val response = apiService.deletePengeluaran(id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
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
