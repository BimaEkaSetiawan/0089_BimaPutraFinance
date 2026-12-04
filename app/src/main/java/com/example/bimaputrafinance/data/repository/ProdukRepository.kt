package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.ErrorResponse
import com.example.bimaputrafinance.data.remote.Produk
import kotlinx.serialization.json.Json
import java.net.ConnectException

class ProdukRepository(private val apiService: ApiService) {

    suspend fun getProduk(search: String? = null): Result<List<Produk>> {
        return try {
            val response = apiService.getProduk(if (search.isNullOrBlank()) null else search)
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

    suspend fun getProdukById(id: String): Result<Produk> {
        return try {
            val response = apiService.getProdukById(id)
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

    suspend fun createProduk(produk: Produk): Result<Unit> {
        return try {
            val response = apiService.createProduk(produk)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduk(id: String, produk: Produk): Result<Unit> {
        return try {
            val response = apiService.updateProduk(id, produk)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(parseError(response.errorBody()?.string())))
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduk(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteProduk(id)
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
