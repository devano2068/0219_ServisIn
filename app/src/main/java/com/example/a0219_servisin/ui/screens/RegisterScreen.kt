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
import com.example.a0219_servisin.ui.components.Validators
import com.example.a0219_servisin.ui.components.appFieldColors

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

    val namaErr = if (nama.isEmpty()) null else Validators.nama(nama)
    val emailErr = if (email.isEmpty()) null else Validators.email(email)
    val hpErr = if (noHp.isEmpty()) null else Validators.noHp(noHp)
    val passErr = if (password.isEmpty()) null else Validators.password(password)

    val isSuccess = state.successMessage != null
    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Pendaftaran berhasil", state.successMessage!!)
        state.error != null -> ToastData(DialogType.ERROR, "Pendaftaran gagal", state.error!!)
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
                title = "Buat Akun",
                subtitle = "Daftar dan pesan servis dalam hitungan menit",
                height = 200.dp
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
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama lengkap") },
                        singleLine = true, shape = shape, colors = appFieldColors(),
                        isError = namaErr != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        supportingText = { Text(namaErr ?: "Huruf, angka, dan spasi") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true, shape = shape, colors = appFieldColors(),
                        isError = emailErr != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email, imeAction = ImeAction.Next
                        ),
                        supportingText = { Text(emailErr ?: "Gunakan @gmail.com atau @servisin.com") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = noHp, onValueChange = { noHp = it },
                        label = { Text("No. HP (opsional)") },
                        singleLine = true, shape = shape, colors = appFieldColors(),
                        isError = hpErr != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next
                        ),
                        supportingText = { Text(hpErr ?: "Angka saja, 10-15 digit") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true, shape = shape, colors = appFieldColors(),
                        isError = passErr != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password, imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!state.loading && !isSuccess) {
                                    viewModel.register(nama, email, noHp, password)
                                }
                            }
                        ),
                        supportingText = { Text(passErr ?: "Huruf dan angka saja, minimal 6 karakter") },
                        visualTransformation = if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(if (showPassword) "Sembunyi" else "Lihat")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.register(nama, email, noHp, password) },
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
                            Text("Daftar", fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text("Sudah punya akun? Masuk") }
                    Spacer(Modifier.height(24.dp))
                }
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