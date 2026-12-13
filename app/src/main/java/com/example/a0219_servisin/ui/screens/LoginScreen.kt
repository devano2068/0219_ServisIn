package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.ResultDialog

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.clearState() }

    state.successMessage?.let { pesan ->
        ResultDialog(
            type = DialogType.SUCCESS,
            title = "Login Berhasil",
            message = pesan,
            buttonText = "Lanjut",
            onDismiss = {
                viewModel.clearState()
                onLoginSuccess()
            }
        )
    }
    state.error?.let { pesan ->
        ResultDialog(
            type = DialogType.ERROR,
            title = "Login Gagal",
            message = pesan,
            onDismiss = { viewModel.clearState() }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ServisIn", style = MaterialTheme.typography.headlineLarge)
        Text("Masuk ke akun Anda", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { viewModel.login(email, password) },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Masuk")
            }
        }
        TextButton(onClick = onGoToRegister) { Text("Belum punya akun? Daftar") }
    }
}