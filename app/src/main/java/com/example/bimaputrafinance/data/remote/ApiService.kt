package com.example.bimaputrafinance.data.remote

import com.example.bimaputrafinance.model.LaporanResponse
import com.example.bimaputrafinance.model.TransaksiLaporan
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<RefreshResponse>

    @GET("auth/me")
    suspend fun getMe(): Response<UserDto>

    // --- Petani ---
    @GET("petani")
    suspend fun getPetani(@Query("search") search: String? = null): Response<List<Petani>>

    @GET("petani/{id}")
    suspend fun getPetaniById(@Path("id") id: String): Response<Petani>

    @POST("petani")
    suspend fun createPetani(@Body petani: Petani): Response<Petani>

    @PUT("petani/{id}")
    suspend fun updatePetani(@Path("id") id: String, @Body petani: Petani): Response<Petani>

    @DELETE("petani/{id}")
    suspend fun deletePetani(@Path("id") id: String): Response<Unit>

    // --- Pelanggan ---
    @GET("pelanggan")
    suspend fun getPelanggan(@Query("search") search: String? = null): Response<List<Pelanggan>>

    @GET("pelanggan/{id}")
    suspend fun getPelangganById(@Path("id") id: String): Response<Pelanggan>

    @POST("pelanggan")
    suspend fun createPelanggan(@Body pelanggan: Pelanggan): Response<Pelanggan>

    @PUT("pelanggan/{id}")
    suspend fun updatePelanggan(@Path("id") id: String, @Body pelanggan: Pelanggan): Response<Pelanggan>

    @DELETE("pelanggan/{id}")
    suspend fun deletePelanggan(@Path("id") id: String): Response<Unit>

    // --- Produk ---
    @GET("produk")
    suspend fun getProduk(@Query("search") search: String? = null): Response<List<Produk>>

    @GET("produk/{id}")
    suspend fun getProdukById(@Path("id") id: String): Response<Produk>

    @POST("produk")
    suspend fun createProduk(@Body produk: Produk): Response<Produk>

    @PUT("produk/{id}")
    suspend fun updateProduk(@Path("id") id: String, @Body produk: Produk): Response<Produk>

    @DELETE("produk/{id}")
    suspend fun deleteProduk(@Path("id") id: String): Response<Unit>

    // --- Pembelian ---
    @GET("pembelian")
    suspend fun getPembelian(@Query("search") search: String? = null): Response<List<Pembelian>>

    @GET("pembelian/{id}")
    suspend fun getPembelianById(@Path("id") id: String): Response<Pembelian>

    @POST("pembelian")
    suspend fun createPembelian(@Body pembelian: Pembelian): Response<Pembelian>

    @PUT("pembelian/{id}")
    suspend fun updatePembelian(@Path("id") id: String, @Body pembelian: Pembelian): Response<Pembelian>

    @DELETE("pembelian/{id}")
    suspend fun deletePembelian(@Path("id") id: String): Response<Unit>

    // --- Penjualan ---
    @GET("penjualan")
    suspend fun getPenjualan(@Query("search") search: String? = null): Response<List<Penjualan>>

    @GET("penjualan/{id}")
    suspend fun getPenjualanById(@Path("id") id: String): Response<Penjualan>

    @POST("penjualan")
    suspend fun createPenjualan(@Body penjualan: Penjualan): Response<Penjualan>

    @PUT("penjualan/{id}")
    suspend fun updatePenjualan(@Path("id") id: String, @Body penjualan: Penjualan): Response<Penjualan>

    @DELETE("penjualan/{id}")
    suspend fun deletePenjualan(@Path("id") id: String): Response<Unit>

    // --- Pengeluaran ---
    @GET("pengeluaran")
    suspend fun getPengeluaran(): Response<List<Pengeluaran>>

    @GET("pengeluaran/{id}")
    suspend fun getPengeluaranById(@Path("id") id: String): Response<Pengeluaran>

    @POST("pengeluaran")
    suspend fun createPengeluaran(@Body pengeluaran: Pengeluaran): Response<Pengeluaran>

    @PUT("pengeluaran/{id}")
    suspend fun updatePengeluaran(@Path("id") id: String, @Body pengeluaran: Pengeluaran): Response<Pengeluaran>

    @DELETE("pengeluaran/{id}")
    suspend fun deletePengeluaran(@Path("id") id: String): Response<Unit>

    // --- Stok ---
    @GET("stok")
    suspend fun getStok(): Response<StokResponse>

    // --- Laporan ---
    @GET("laporan")
    suspend fun getLaporan(@Query("mulai") mulai: String, @Query("akhir") akhir: String): Response<LaporanResponse>

    @GET("laporan/transaksi")
    suspend fun getTransaksiLaporan(@Query("mulai") mulai: String, @Query("akhir") akhir: String): Response<List<TransaksiLaporan>>
}
