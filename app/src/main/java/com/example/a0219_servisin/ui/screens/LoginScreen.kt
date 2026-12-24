package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.ui.components.AuthHeader
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.components.appFieldColors

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.clearState() }

    val isSuccess = state.successMessage != null
    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Login berhasil", state.successMessage!!)
        state.error != null -> ToastData(DialogType.ERROR, "Login gagal", state.error!!)
        else -> null
    }
    val shape = RoundedCornerShape(14.dp)

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            AuthHeader(
                title = "ServisIn",
                subtitle = "Servis panggilan, cepat dan terpercaya",
                height = 240.dp
            )

            Surface(
                modifier = Modifier.fillMaxWidth().offset(y = (-32).dp),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(24.dp)
                ) {
                    Text(
                        "Selamat datang kembali", fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Masuk untuk memesan jasa servis", color = Color(0xFF6B7280))
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = shape,
                        colors = appFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        shape = shape,
                        colors = appFieldColors(),
                        visualTransformation = if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (!state.loading && !isSuccess) viewModel.login(email, password) }
                        ),
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(if (showPassword) "Sembunyi" else "Lihat")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.login(email, password) },
                        enabled = !state.loading && !isSuccess,
                        shape = shape,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        if (state.loading) {
                            CircularProgressIndicator(
                                Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White
                            )
                        } else {
                            Text("Masuk", fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(
                        onClick = onGoToRegister,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text("Belum punya akun? Daftar") }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        ToastHost(
            toast = toast,
            durationMs = if (isSuccess) 1400 else 3000,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = {
                viewModel.clearState()
                if (isSuccess) onLoginSuccess()
            }
        )
    }
}