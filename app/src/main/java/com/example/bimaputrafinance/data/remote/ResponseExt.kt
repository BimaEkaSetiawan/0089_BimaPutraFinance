package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.json.Json
import retrofit2.Response
import java.net.ConnectException

private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

fun <T> Response<T>.parseError(): ApiException {
    val httpCode = code().toString()
    val errorBodyStr = errorBody()?.string()
    if (errorBodyStr.isNullOrEmpty()) {
        return ApiException("Terjadi kesalahan", errorCode = httpCode)
    }
    return try {
        val errorResponse = json.decodeFromString<ErrorResponse>(errorBodyStr)
        ApiException(
            errorMessage = errorResponse.message,
            errorCode = errorResponse.code ?: httpCode,
            errorDetails = errorResponse.errors
        )
    } catch (e: Exception) {
        ApiException("Terjadi kesalahan pada server", errorCode = httpCode)
    }
}
