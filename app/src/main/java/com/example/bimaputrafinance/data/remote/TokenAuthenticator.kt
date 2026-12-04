package com.example.bimaputrafinance.data.remote

import com.example.bimaputrafinance.data.local.TokenStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val apiServiceProvider: () -> ApiService, // Pakai lambda supaya tidak circular dependency
    val sessionExpiredFlow: MutableSharedFlow<Unit>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Cek jika sudah pernah mencoba refresh untuk request ini
        if (response.request.header("Authorization") == null) {
            return null
        }

        synchronized(this) {
            val oldAccessToken = runBlocking { tokenStore.accessToken.firstOrNull() }
            val currentHeaderToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            // Bila token di storage sudah beda dari request, berarti thread lain sudah refresh
            if (oldAccessToken != null && oldAccessToken != currentHeaderToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $oldAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenStore.refreshToken.firstOrNull() }
            if (refreshToken.isNullOrEmpty()) {
                triggerSessionExpired()
                return null
            }

            try {
                // Panggil refreshSync dari OkHttp thread (synchronous call)
                val refreshResponse = apiServiceProvider().refreshSync(RefreshRequest(refreshToken)).execute()

                if (refreshResponse.isSuccessful) {
                    val body = refreshResponse.body()
                    if (body != null) {
                        runBlocking { tokenStore.saveTokens(body.accessToken, body.refreshToken) }
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer ${body.accessToken}")
                            .build()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Gagal refresh
            triggerSessionExpired()
            return null
        }
    }

    private fun triggerSessionExpired() {
        runBlocking { 
            tokenStore.clearTokens() 
            sessionExpiredFlow.emit(Unit)
        }
    }
}
