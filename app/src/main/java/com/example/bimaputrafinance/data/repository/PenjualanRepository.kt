package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.Penjualan
import com.example.bimaputrafinance.data.remote.parseError
import java.net.ConnectException

class PenjualanRepository(private val apiService: ApiService) {

    suspend fun getPenjualan(search: String? = null): Result<List<Penjualan>> {
        return try {
            val response = apiService.getPenjualan(if (search.isNullOrBlank()) null else search)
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

    suspend fun getPenjualanById(id: String): Result<Penjualan> {
        return try {
            val response = apiService.getPenjualanById(id)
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

    suspend fun createPenjualan(penjualan: Penjualan): Result<Unit> {
        return try {
            val response = apiService.createPenjualan(penjualan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePenjualan(id: String, penjualan: Penjualan): Result<Unit> {
        return try {
            val response = apiService.updatePenjualan(id, penjualan)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePenjualan(id: String): Result<Unit> {
        return try {
            val response = apiService.deletePenjualan(id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}
