package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.ErrorResponse
import com.example.bimaputrafinance.data.remote.Pelanggan
import kotlinx.serialization.json.Json
import java.net.ConnectException

class PelangganRepository(private val apiService: ApiService) {

    suspend fun getPelanggan(search: String? = null): Result<List<Pelanggan>> {
        return try {
            val response = apiService.getPelanggan(if (search.isNullOrBlank()) null else search)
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

    suspend fun getPelangganById(id: String): Result<Pelanggan> {
        return try {
            val response = apiService.getPelangganById(id)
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

    suspend fun createPelanggan(pelanggan: Pelanggan): Result<Unit> {
        return try {
            val response = apiService.createPelanggan(pelanggan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePelanggan(id: String, pelanggan: Pelanggan): Result<Unit> {
        return try {
            val response = apiService.updatePelanggan(id, pelanggan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePelanggan(id: String): Result<Unit> {
        return try {
            val response = apiService.deletePelanggan(id)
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
