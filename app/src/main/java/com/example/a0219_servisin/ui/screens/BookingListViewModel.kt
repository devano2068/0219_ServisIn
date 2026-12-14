package com.example.a0219_servisin.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.MessageResponse
import com.example.a0219_servisin.data.model.UpdateBookingRequest
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.example.a0219_servisin.data.remote.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

data class BookingListUiState(
    val loading: Boolean = false,
    val busy: Boolean = false,
    val items: List<BookingItem> = emptyList(),
    val error: String? = null,
    val actionError: String? = null,
    val successMessage: String? = null,
    val sessionExpired: Boolean = false
)

class BookingListViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)

    private val _state = MutableStateFlow(BookingListUiState())
    val state: StateFlow<BookingListUiState> = _state.asStateFlow()

    private val noConnection =
        "Tidak dapat terhubung ke server. Pastikan backend dan MySQL menyala."

    fun clearMessages() {
        _state.value = _state.value.copy(successMessage = null, actionError = null)
    }

    private suspend fun bearer(): String? = tokenManager.token.first()?.let { "Bearer $it" }

    private suspend fun fetch() {
        _state.value = _state.value.copy(loading = true, error = null)
        try {
            val b = bearer()
            if (b == null) {
                _state.value = _state.value.copy(loading = false, sessionExpired = true)
                return
            }
            val res = RetrofitClient.api.getBookings(b)
            val body = res.body()
            _state.value = when {
                res.isSuccessful && body != null ->
                    _state.value.copy(loading = false, items = body.data)
                res.code() == 401 ->
                    _state.value.copy(loading = false, sessionExpired = true)
                else ->
                    _state.value.copy(loading = false, error = "Gagal memuat pesanan (kode ${res.code()})")
            }
        } catch (e: IOException) {
            _state.value = _state.value.copy(loading = false, error = noConnection)
        } catch (e: Exception) {
            _state.value = _state.value.copy(loading = false, error = "Terjadi kesalahan: ${e.message}")
        }
    }

    fun load() {
        viewModelScope.launch { fetch() }
    }

    private fun act(successText: String, call: suspend (String) -> Response<MessageResponse>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(busy = true)
            try {
                val b = bearer()
                if (b == null) {
                    _state.value = _state.value.copy(busy = false, sessionExpired = true)
                    return@launch
                }
                val res = call(b)
                when {
                    res.isSuccessful -> {
                        _state.value = _state.value.copy(busy = false, successMessage = successText)
                        fetch()
                    }
                    res.code() == 401 ->
                        _state.value = _state.value.copy(busy = false, sessionExpired = true)
                    else ->
                        _state.value = _state.value.copy(busy = false, actionError = parseApiError(res))
                }
            } catch (e: IOException) {
                _state.value = _state.value.copy(busy = false, actionError = noConnection)
            } catch (e: Exception) {
                _state.value = _state.value.copy(busy = false, actionError = "Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun cancel(id: Long) = act("Pesanan berhasil dibatalkan.") { b ->
        RetrofitClient.api.cancelBooking(b, id)
    }

    fun reschedule(id: Long, tanggal: String, jam: String, alamat: String, catatan: String) =
        act("Jadwal pesanan berhasil diubah.") { b ->
            RetrofitClient.api.updateBooking(
                b, id,
                UpdateBookingRequest(
                    tanggal_servis = tanggal,
                    jam_servis = "$jam:00",
                    alamat_servis = alamat.trim(),
                    catatan = catatan.trim()
                )
            )
        }
}