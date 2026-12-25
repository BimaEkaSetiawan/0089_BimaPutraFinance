package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.Pelanggan
import com.example.bimaputrafinance.data.remote.parseError
import java.net.ConnectException

class PelangganRepository(private val apiService: ApiService) {

    suspend fun getPelanggan(search: String? = null): Result<List<Pelanggan>> {
        return try {
            val response = apiService.getPelanggan(if (search.isNullOrBlank()) null else search)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(response.parseError())
            }
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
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
                Result.failure(response.parseError())
            }
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPelanggan(pelanggan: Pelanggan): Result<Unit> {
        return try {
            val response = apiService.createPelanggan(pelanggan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePelanggan(id: String, pelanggan: Pelanggan): Result<Unit> {
        return try {
            val response = apiService.updatePelanggan(id, pelanggan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePelanggan(id: String): Result<Unit> {
        return try {
            val response = apiService.deletePelanggan(id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}
