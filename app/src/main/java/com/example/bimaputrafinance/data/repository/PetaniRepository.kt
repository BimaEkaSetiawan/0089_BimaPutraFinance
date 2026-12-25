package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.Petani
import com.example.bimaputrafinance.data.remote.parseError
import java.net.ConnectException

class PetaniRepository(private val apiService: ApiService) {

    suspend fun getPetani(search: String? = null): Result<List<Petani>> {
        return try {
            val response = apiService.getPetani(if (search.isNullOrBlank()) null else search)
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

    suspend fun getPetaniById(id: String): Result<Petani> {
        return try {
            val response = apiService.getPetaniById(id)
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

    suspend fun createPetani(petani: Petani): Result<Unit> {
        return try {
            val response = apiService.createPetani(petani)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePetani(id: String, petani: Petani): Result<Unit> {
        return try {
            val response = apiService.updatePetani(id, petani)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePetani(id: String): Result<Unit> {
        return try {
            val response = apiService.deletePetani(id)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(response.parseError())
        } catch (e: ConnectException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

