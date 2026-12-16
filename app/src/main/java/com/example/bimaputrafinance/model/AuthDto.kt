package com.example.bimaputrafinance.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val nama: String,
    val email: String,
    val role: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class RegisterResponse(
    val user: UserDto
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class ErrorResponse(
    val message: String,
    val code: String? = null,
    val errors: Map<String, String>? = null
)
