package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.ui.components.AuthHeader
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegistered: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.clearState() }

    val isSuccess = state.successMessage != null
    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Pendaftaran berhasil", state.successMessage!!)
        state.error != null -> ToastData(DialogType.ERROR, "Pendaftaran gagal", state.error!!)
        else -> null
    }
    val shape = RoundedCornerShape(14.dp)

    Box(Modifier.fillMaxSize()) {
        AuthHeader(title = "Buat Akun", subtitle = "Daftar dan pesan servis dalam hitungan menit", height = 220.dp)

        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 170.dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(24.dp)
            ) {
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama lengkap") },
                    singleLine = true, shape = shape, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(email, { email = it }, label = { Text("Email") },
                    singleLine = true, shape = shape, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(noHp, { noHp = it }, label = { Text("No. HP") },
                    singleLine = true, shape = shape, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (min. 6 karakter)") },
                    singleLine = true,
                    shape = shape,
                    visualTransformation = if (showPassword) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Sembunyi" else "Lihat")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.register(nama, email, noHp, password) },
                    enabled = !state.loading && !isSuccess,
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (state.loading) {
                        CircularProgressIndicator(
                            Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White
                        )
                    } else {
                        Text("Daftar", fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Sudah punya akun? Masuk") }
            }
        }

        ToastHost(
            toast = toast,
            durationMs = if (isSuccess) 1600 else 3000,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = {
                viewModel.clearState()
                if (isSuccess) onRegistered()
            }
        )
    }
}