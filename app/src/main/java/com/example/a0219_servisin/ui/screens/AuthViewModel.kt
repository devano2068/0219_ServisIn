package com.example.a0219_servisin.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0219_servisin.data.local.TokenManager
import com.example.a0219_servisin.data.model.ApiError
import com.example.a0219_servisin.data.model.LoginRequest
import com.example.a0219_servisin.data.model.RegisterRequest
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    val tokenManager = TokenManager(app)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    /** Dipanggil saat dialog ditutup atau layar baru dibuka. */
    fun clearState() { _state.value = AuthUiState() }

    suspend fun hasSession(): Boolean = tokenManager.token.first() != null

    private fun parseError(res: Response<*>): String = try {
        Gson().fromJson(res.errorBody()?.string(), ApiError::class.java)?.message
            ?: "Terjadi kesalahan"
    } catch (e: Exception) {
        "Terjadi kesalahan"
    }

    private val noConnection =
        "Tidak dapat terhubung ke server. Pastikan backend dan MySQL menyala."

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            try {
                val res = RetrofitClient.api.login(LoginRequest(email.trim(), password))
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    tokenManager.save(body.token, body.data.role, body.data.nama_lengkap)
                    _state.value = AuthUiState(
                        successMessage = "Selamat datang, ${body.data.nama_lengkap}!"
                    )
                } else {
                    _state.value = AuthUiState(error = parseError(res))
                }
            } catch (e: IOException) {
                _state.value = AuthUiState(error = noConnection)
            } catch (e: Exception) {
                _state.value = AuthUiState(error = "Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun register(nama: String, email: String, noHp: String, password: String) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Nama, email, dan password wajib diisi")
            return
        }
        if (password.length < 6) {
            _state.value = AuthUiState(error = "Password minimal 6 karakter")
            return
        }
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            try {
                val res = RetrofitClient.api.register(
                    RegisterRequest(nama.trim(), email.trim(), noHp.trim(), password)
                )
                if (res.isSuccessful) {
                    _state.value = AuthUiState(
                        successMessage = "Akun berhasil dibuat. Silakan login."
                    )
                } else {
                    _state.value = AuthUiState(error = parseError(res))
                }
            } catch (e: IOException) {
                _state.value = AuthUiState(error = noConnection)
            } catch (e: Exception) {
                _state.value = AuthUiState(error = "Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            tokenManager.clear()
            onDone()
        }
    }
}