package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.Produk
import com.example.bimaputrafinance.data.remote.parseError
import java.net.ConnectException

class ProdukRepository(private val apiService: ApiService) {

    suspend fun getProduk(search: String? = null): Result<List<Produk>> {
        return try {
            val response = apiService.getProduk(if (search.isNullOrBlank()) null else search)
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

    suspend fun getProdukById(id: String): Result<Produk> {
        return try {
            val response = apiService.getProdukById(id)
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

    suspend fun createProduk(produk: Produk): Result<Unit> {
        return try {
            val response = apiService.createProduk(produk)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduk(id: String, produk: Produk): Result<Unit> {
        return try {
            val response = apiService.updateProduk(id, produk)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduk(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteProduk(id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}
