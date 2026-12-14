package com.example.a0219_servisin.data.remote

import com.example.a0219_servisin.data.model.BookingListResponse
import com.example.a0219_servisin.data.model.BookingRequest
import com.example.a0219_servisin.data.model.BookingResponse
import com.example.a0219_servisin.data.model.LoginRequest
import com.example.a0219_servisin.data.model.LoginResponse
import com.example.a0219_servisin.data.model.MessageResponse
import com.example.a0219_servisin.data.model.RegisterRequest
import com.example.a0219_servisin.data.model.RegisterResponse
import com.example.a0219_servisin.data.model.ServiceListResponse
import com.example.a0219_servisin.data.model.UpdateBookingRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/services")
    suspend fun getServices(@Header("Authorization") bearer: String): Response<ServiceListResponse>

    @POST("api/bookings")
    suspend fun createBooking(
        @Header("Authorization") bearer: String,
        @Body body: BookingRequest
    ): Response<BookingResponse>

    @GET("api/bookings")
    suspend fun getBookings(@Header("Authorization") bearer: String): Response<BookingListResponse>

    @PUT("api/bookings/{id}")
    suspend fun updateBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Body body: UpdateBookingRequest
    ): Response<MessageResponse>

    @PATCH("api/bookings/{id}/cancel")
    suspend fun cancelBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long
    ): Response<MessageResponse>
}