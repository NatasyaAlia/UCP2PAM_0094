package com.example.ternakku.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserData
)

data class RegisterResponse(
    val message: String,
    val data: UserData? = null
)

data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationError>? = null
)

data class ValidationError(
    @SerializedName("msg")
    val message: String? = null,
    val path: String? = null
)