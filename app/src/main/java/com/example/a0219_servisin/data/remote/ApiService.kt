package com.example.a0219_servisin.data.remote

import com.example.a0219_servisin.data.model.AssignRequest
import com.example.a0219_servisin.data.model.BookingListResponse
import com.example.a0219_servisin.data.model.BookingRequest
import com.example.a0219_servisin.data.model.BookingResponse
import com.example.a0219_servisin.data.model.LoginRequest
import com.example.a0219_servisin.data.model.LoginResponse
import com.example.a0219_servisin.data.model.MessageResponse
import com.example.a0219_servisin.data.model.RegisterRequest
import com.example.a0219_servisin.data.model.RegisterResponse
import com.example.a0219_servisin.data.model.ScheduleRequest
import com.example.a0219_servisin.data.model.ServiceBody
import com.example.a0219_servisin.data.model.ServiceListResponse
import com.example.a0219_servisin.data.model.TechnicianListResponse
import com.example.a0219_servisin.data.model.UpdateBookingRequest
import com.example.a0219_servisin.data.model.VerifyRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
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

    @PATCH("api/bookings/{id}/complete")
    suspend fun completeBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long
    ): Response<MessageResponse>

    @Multipart
    @POST("api/bookings/{id}/payment")
    suspend fun payBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Part("metode_pembayaran") metode: RequestBody,
        @Part bukti: MultipartBody.Part
    ): Response<MessageResponse>

    // ---- Admin ----
    @GET("api/technicians")
    suspend fun getTechnicians(@Header("Authorization") bearer: String): Response<TechnicianListResponse>

    @PATCH("api/transactions/{id}/verify")
    suspend fun verifyTransaction(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Body body: VerifyRequest
    ): Response<MessageResponse>

    @PATCH("api/bookings/{id}/technician")
    suspend fun assignTechnician(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Body body: AssignRequest
    ): Response<MessageResponse>

    @PATCH("api/bookings/{id}/schedule")
    suspend fun adminSchedule(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Body body: ScheduleRequest
    ): Response<MessageResponse>

    @POST("api/services")
    suspend fun createService(
        @Header("Authorization") bearer: String,
        @Body body: ServiceBody
    ): Response<MessageResponse>

    @PUT("api/services/{id}")
    suspend fun updateService(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long,
        @Body body: ServiceBody
    ): Response<MessageResponse>

    @DELETE("api/services/{id}")
    suspend fun deleteService(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PATCH("api/bookings/{id}/start")
    suspend fun startBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long
    ): Response<MessageResponse>

    @PATCH("api/bookings/{id}/complete")
    suspend fun completeBooking(
        @Header("Authorization") bearer: String,
        @Path("id") id: Long
    ): Response<MessageResponse>
}
