package com.example.a0219_servisin.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.ApiError
import com.example.a0219_servisin.data.model.BookingRequest
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

data class BookingUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val sessionExpired: Boolean = false
)

class BookingViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)

    private val _state = MutableStateFlow(BookingUiState())
    val state: StateFlow<BookingUiState> = _state.asStateFlow()

    fun clearState() { _state.value = BookingUiState() }

    fun showError(message: String) { _state.value = BookingUiState(error = message) }

    private fun parseError(res: Response<*>): String = try {
        Gson().fromJson(res.errorBody()?.string(), ApiError::class.java)?.message
            ?: "Terjadi kesalahan"
    } catch (e: Exception) {
        "Terjadi kesalahan"
    }

    fun create(
        idService: Long,
        tanggal: String,
        jam: String,
        alamat: String,
        catatan: String
    ) {
        viewModelScope.launch {
            _state.value = BookingUiState(loading = true)
            try {
                val token = tokenManager.token.first()
                if (token == null) {
                    _state.value = BookingUiState(sessionExpired = true)
                    return@launch
                }
                val req = BookingRequest(
                    id_service = idService,
                    tanggal_servis = tanggal,
                    jam_servis = "$jam:00",
                    alamat_servis = alamat.trim(),
                    catatan = catatan.trim().ifBlank { null }
                )
                val res = RetrofitClient.api.createBooking("Bearer $token", req)
                when {
                    res.isSuccessful ->
                        _state.value = BookingUiState(
                            successMessage = "Pesanan dibuat dan menunggu pembayaran."
                        )
                    res.code() == 401 ->
                        _state.value = BookingUiState(sessionExpired = true)
                    else ->
                        _state.value = BookingUiState(error = parseError(res))
                }
            } catch (e: IOException) {
                _state.value = BookingUiState(
                    error = "Tidak dapat terhubung ke server. Pastikan backend dan MySQL menyala."
                )
            } catch (e: Exception) {
                _state.value = BookingUiState(error = "Terjadi kesalahan: ${e.message}")
            }
        }
    }
}