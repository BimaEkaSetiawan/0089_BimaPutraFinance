package com.example.bimaputrafinance.data.repository

import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.model.LaporanResponse
import com.example.bimaputrafinance.model.TransaksiLaporan
import java.net.ConnectException

class LaporanRepository(private val apiService: ApiService) {

    suspend fun getLaporan(mulai: String, akhir: String): Result<LaporanResponse> {
        return try {
            val response = apiService.getLaporan(mulai, akhir)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengambil data laporan"))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTransaksiLaporan(mulai: String, akhir: String): Result<List<TransaksiLaporan>> {
        return try {
            val response = apiService.getTransaksiLaporan(mulai, akhir)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Gagal mengambil data transaksi CSV"))
            }
        } catch (e: ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
