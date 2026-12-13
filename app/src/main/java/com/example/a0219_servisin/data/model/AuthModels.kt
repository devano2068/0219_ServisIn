package com.example.a0219_servisin.data.model

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nama_lengkap: String,
    val email: String,
    val no_hp: String,
    val password: String
)

data class UserData(
    val id_user: Long,
    val nama_lengkap: String,
    val email: String,
    val role: String
)

data class LoginResponse(val message: String, val token: String, val data: UserData)

data class RegisterResponse(val message: String)

data class ApiError(val message: String?)