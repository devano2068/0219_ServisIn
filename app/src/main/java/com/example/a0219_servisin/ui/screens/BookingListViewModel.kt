package com.example.a0219_servisin.ui.screens

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.MessageResponse
import com.example.a0219_servisin.data.model.UpdateBookingRequest
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.example.a0219_servisin.data.remote.parseApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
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
        val res = RetrofitClient.api.cancelBooking(b, id)
        if (!res.isSuccessful && res.code() != 401) {
            RetrofitClient.api.updateBooking(b, id, UpdateBookingRequest(status_booking = "CANCELLED"))
        } else res
    }

    fun complete(id: Long) = act("Servis berhasil diselesaikan. Terima kasih!") { b ->
        val res = RetrofitClient.api.completeBooking(b, id)
        if (!res.isSuccessful && res.code() != 401) {
            RetrofitClient.api.updateBooking(b, id, UpdateBookingRequest(status_booking = "COMPLETED"))
        } else res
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

    /** Kecilkan foto agar di bawah batas 2 MB backend, simpan sebagai JPEG sementara. */
    private fun compressToJpeg(uri: Uri): File {
        val resolver = getApplication<Application>().contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw IllegalStateException("Foto tidak dapat dibaca")
        val file = File(getApplication<Application>().cacheDir, "bukti_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        return file
    }

    fun pay(id: Long, metode: String, uri: Uri) =
        act("Pembayaran terkirim, menunggu verifikasi Admin.") { b ->
            val file = withContext(Dispatchers.IO) { compressToJpeg(uri) }
            try {
                val metodeBody = metode.toRequestBody("text/plain".toMediaType())
                val part = MultipartBody.Part.createFormData(
                    "bukti", file.name, file.asRequestBody("image/jpeg".toMediaType())
                )
                RetrofitClient.api.payBooking(b, id, metodeBody, part)
            } finally {
                file.delete()
            }
        }
}