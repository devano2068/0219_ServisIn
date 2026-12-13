package com.example.a0219_servisin.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

data class ServiceUiState(
    val loading: Boolean = false,
    val items: List<ServiceItem> = emptyList(),
    val error: String? = null,
    val sessionExpired: Boolean = false
)

class ServiceViewModel(app: Application) : AndroidViewModel(app) {
    private val tokenManager = TokenManager(app)

    private val _state = MutableStateFlow(ServiceUiState())
    val state: StateFlow<ServiceUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val token = tokenManager.token.first()
                if (token == null) {
                    _state.value = ServiceUiState(sessionExpired = true)
                    return@launch
                }
                val res = RetrofitClient.api.getServices("Bearer $token")
                val body = res.body()
                when {
                    res.isSuccessful && body != null ->
                        _state.value = ServiceUiState(items = body.data)
                    res.code() == 401 ->
                        _state.value = ServiceUiState(
                            error = "Sesi berakhir, silakan login ulang",
                            sessionExpired = true
                        )
                    else ->
                        _state.value = ServiceUiState(error = "Gagal memuat jasa (kode ${res.code()})")
                }
            } catch (e: IOException) {
                _state.value = ServiceUiState(error = "Tidak dapat terhubung ke server. Pastikan backend dan MySQL menyala.")
            } catch (e: Exception) {
                _state.value = ServiceUiState(error = "Terjadi kesalahan: ${e.message}")
            }
        }
    }
}