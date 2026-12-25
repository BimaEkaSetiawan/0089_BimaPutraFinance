package com.example.bimaputrafinance.data.remote

import java.io.IOException

class ApiException(
    val errorMessage: String,
    val errorCode: String? = null,
    val errorDetails: Map<String, String>? = null
) : IOException(errorMessage)
