package com.example.a0219_servisin.data.remote

import com.example.a0219_servisin.data.model.LoginRequest
import com.example.a0219_servisin.data.model.LoginResponse
import com.example.a0219_servisin.data.model.RegisterRequest
import com.example.a0219_servisin.data.model.RegisterResponse
import com.example.a0219_servisin.data.model.ServiceListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/services")
    suspend fun getServices(@Header("Authorization") bearer: String): Response<ServiceListResponse>
}