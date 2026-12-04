package com.example.bimaputrafinance.data.remote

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
}
