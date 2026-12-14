package com.example.a0219_servisin.data.remote

import com.example.a0219_servisin.data.model.ApiError
import com.google.gson.Gson
import retrofit2.Response

fun parseApiError(res: Response<*>): String = try {
    Gson().fromJson(res.errorBody()?.string(), ApiError::class.java)?.message
        ?: "Terjadi kesalahan"
} catch (e: Exception) {
    "Terjadi kesalahan"
}