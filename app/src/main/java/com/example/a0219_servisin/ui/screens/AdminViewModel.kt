package com.example.a0219_servisin.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.AssignRequest
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.MessageResponse
import com.example.a0219_servisin.data.model.ScheduleRequest
import com.example.a0219_servisin.data.model.ServiceBody
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.data.model.TechnicianItem
import com.example.a0219_servisin.data.model.UpdateBookingRequest
import com.example.a0219_servisin.data.model.VerifyRequest
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.example.a0219_servisin.data.remote.parseApiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

data class AdminUiState(
    val loading: Boolean = false,
    val busy: Boolean = false,
    val bookings: List<BookingItem> = emptyList(),
    val services: List<ServiceItem> = emptyList(),
    val technicians: List<TechnicianItem> = emptyList(),
    val error: String? = null,
    val actionError: String? = null,
    val successMessage: String? = null,
    val sessionExpired: Boolean = false
)

class AdminViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)

    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    private val noConnection =
        "Tidak dapat terhubung ke server. Pastikan backend dan MySQL menyala."

    fun clearMessages() {
        _state.value = _state.value.copy(successMessage = null, actionError = null)
    }

    private suspend fun bearer(): String? = tokenManager.token.first()?.let { "Bearer $it" }

    private suspend fun fetchAll(b: String) {
        val o = RetrofitClient.api.getBookings(b)
        val s = RetrofitClient.api.getServices(b)
        val t = RetrofitClient.api.getTechnicians(b)
        val cur = _state.value
        _state.value = cur.copy(
            bookings = o.body()?.data ?: cur.bookings,
            services = s.body()?.data ?: cur.services,
            technicians = t.body()?.data ?: cur.technicians,
            error = if (!o.isSuccessful && !s.isSuccessful) "Gagal memuat data (kode ${o.code()})" else null,
            sessionExpired = o.code() == 401 || s.code() == 401
        )
    }

    fun loadAll() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val b = bearer()
                if (b == null) {
                    _state.value = _state.value.copy(loading = false, sessionExpired = true)
                    return@launch
                }
                fetchAll(b)
                _state.value = _state.value.copy(loading = false)
            } catch (e: IOException) {
                _state.value = _state.value.copy(loading = false, error = noConnection)
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = "Terjadi kesalahan: ${e.message}")
            }
        }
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
                        fetchAll(b)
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

    fun verify(idTransaction: Long, status: String) {
        val teks = if (status == "PAID") "Pembayaran diverifikasi, pesanan dikonfirmasi."
        else "Pembayaran ditolak."
        act(teks) { b -> RetrofitClient.api.verifyTransaction(b, idTransaction, VerifyRequest(status)) }
    }

    fun assign(idBooking: Long, idTechnician: Long) =
        act("Teknisi berhasil ditugaskan.") { b ->
            RetrofitClient.api.assignTechnician(b, idBooking, AssignRequest(idTechnician))
        }

    fun reschedule(idBooking: Long, tanggal: String, jam: String) =
        act("Jadwal pesanan berhasil diatur.") { b ->
            RetrofitClient.api.adminSchedule(b, idBooking, ScheduleRequest(tanggal, "$jam:00"))
        }

    fun cancelBooking(idBooking: Long) =
        act("Pesanan berhasil dibatalkan oleh Admin.") { b ->
            val res = RetrofitClient.api.cancelBooking(b, idBooking)
            if (!res.isSuccessful && res.code() != 401) {
                RetrofitClient.api.updateBooking(b, idBooking,
                    UpdateBookingRequest(status_booking = "CANCELLED")
                )
            } else res
        }

    fun createService(body: ServiceBody) =
        act("Jasa berhasil ditambahkan.") { b -> RetrofitClient.api.createService(b, body) }

    fun updateService(id: Long, body: ServiceBody) =
        act("Jasa berhasil diubah.") { b -> RetrofitClient.api.updateService(b, id, body) }

    fun deleteService(id: Long) =
        act("Jasa berhasil dihapus.") { b -> RetrofitClient.api.deleteService(b, id) }

    fun startWork(idBooking: Long) =
        act("Pengerjaan dimulai.") { b -> RetrofitClient.api.startBooking(b, idBooking) }

    fun completeWork(idBooking: Long) =
        act("Pesanan ditandai selesai.") { b -> RetrofitClient.api.completeBooking(b, idBooking) }
}
