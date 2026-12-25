package com.example.bimaputrafinance

import android.content.Context
import com.example.bimaputrafinance.data.local.TokenStore
import com.example.bimaputrafinance.data.remote.ApiService
import com.example.bimaputrafinance.data.remote.AuthInterceptor
import com.example.bimaputrafinance.data.remote.TokenAuthenticator
import com.example.bimaputrafinance.data.repository.AuthRepository
import com.example.bimaputrafinance.data.repository.PelangganRepository
import com.example.bimaputrafinance.data.repository.PembelianRepository
import com.example.bimaputrafinance.data.repository.PengeluaranRepository
import com.example.bimaputrafinance.data.repository.PenjualanRepository
import com.example.bimaputrafinance.data.repository.PetaniRepository
import com.example.bimaputrafinance.data.repository.ProdukRepository
import com.example.bimaputrafinance.data.repository.StokRepository
import com.example.bimaputrafinance.data.repository.LaporanRepository
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class AppContainer(private val context: Context) {
    val tokenStore = TokenStore(context)
    val sessionExpiredFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    // Lazy initialization untuk menghindari circular dependency di TokenAuthenticator
    private val apiService: ApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val authInterceptor = AuthInterceptor(tokenStore)
        
        val tokenAuthenticator = TokenAuthenticator(tokenStore, { apiService }, sessionExpiredFlow)

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
            .create(ApiService::class.java)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenStore)
    }

    val petaniRepository: PetaniRepository by lazy {
        PetaniRepository(apiService)
    }
    
    val pelangganRepository: PelangganRepository by lazy {
        PelangganRepository(apiService)
    }
    
    val produkRepository: ProdukRepository by lazy {
        ProdukRepository(apiService)
    }

    val pembelianRepository: PembelianRepository by lazy {
        PembelianRepository(apiService)
    }

    val penjualanRepository: PenjualanRepository by lazy {
        PenjualanRepository(apiService)
    }

    val pengeluaranRepository: PengeluaranRepository by lazy {
        PengeluaranRepository(apiService)
    }

    val stokRepository: StokRepository by lazy {
        StokRepository(apiService)
    }
    
    val laporanRepository: LaporanRepository by lazy {
        LaporanRepository(apiService)
    }
}
