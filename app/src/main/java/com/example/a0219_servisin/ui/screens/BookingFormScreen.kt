package com.example.a0219_servisin.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.components.rupiah
import com.example.a0219_servisin.ui.components.supportMouseScroll
import com.example.a0219_servisin.ui.theme.BrandAmber
import com.example.a0219_servisin.ui.theme.BrandTeal
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFormScreen(
    service: ServiceItem,
    viewModel: BookingViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val state by viewModel.state.collectAsState()

    var tanggal by remember { mutableStateOf("") }
    var jam by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.clearState() }
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) {
            viewModel.clearState()
            onSessionExpired()
        }
    }

    val isSuccess = state.successMessage != null
    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Pesanan berhasil", state.successMessage!!)
        state.error != null -> ToastData(DialogType.ERROR, "Pesanan gagal", state.error!!)
        else -> null
    }
    val shape = RoundedCornerShape(14.dp)

    fun pilihTanggal() {
        focusManager.clearFocus()
        val c = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, y, m, d -> tanggal = String.format("%04d-%02d-%02d", y, m + 1, d) },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
    }

    fun pilihJam() {
        focusManager.clearFocus()
        TimePickerDialog(
            context,
            { _, h, m -> jam = String.format("%02d:%02d", h, m) },
            9, 0, true
        ).show()
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Pesan jadwal ini?",
            message = "${service.nama_layanan}\n$tanggal pukul $jam\nTotal ${rupiah(service.harga)}\n\nAlamat: ${alamat.trim()}",
            confirmText = "Pesan",
            onConfirm = {
                showConfirm = false
                viewModel.create(service.id_service, tanggal, jam, alamat, catatan)
            },
            onDismiss = { showConfirm = false }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text("Pesan Jadwal", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        TextButton(
                            onClick = onBack,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                        ) { Text("Kembali") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BrandTeal,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            },
            // Tombol dipasang tetap di bawah dan naik di atas keyboard
            bottomBar = {
                Surface(color = Color.White, shadowElevation = 8.dp) {
                    Box(
                        Modifier
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                if (tanggal.isBlank() || jam.isBlank() || alamat.isBlank()) {
                                    viewModel.showError("Tanggal, jam, dan alamat wajib diisi")
                                } else {
                                    showConfirm = true
                                }
                            },
                            enabled = !state.loading && !isSuccess,
                            shape = shape,
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            if (state.loading) {
                                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Text("Pesan Sekarang", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        ) { padding ->
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
                    .verticalScroll(scrollState)
                    .supportMouseScroll(scrollState)
                    .padding(20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).background(BrandTeal.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                service.nama_layanan.take(1).uppercase(),
                                color = BrandTeal, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(service.nama_layanan, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrandAmber.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    rupiah(service.harga),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = Color(0xFF92400E), fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text("Jadwal servis", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tanggal, onValueChange = {}, readOnly = true,
                        label = { Text("Tanggal servis") },
                        placeholder = { Text("Pilih tanggal") },
                        shape = shape, modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihTanggal() })
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = jam, onValueChange = {}, readOnly = true,
                        label = { Text("Jam servis") },
                        placeholder = { Text("Pilih jam") },
                        shape = shape, modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihJam() })
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = alamat, onValueChange = { alamat = it },
                    label = { Text("Alamat lengkap") },
                    minLines = 2, shape = shape, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = catatan, onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") },
                    placeholder = { Text("Contoh: AC tidak dingin") },
                    minLines = 2, shape = shape, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(32.dp))
            }
        }

        ToastHost(
            toast = toast,
            durationMs = if (isSuccess) 1800 else 3000,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = {
                viewModel.clearState()
                if (isSuccess) onFinished()
            }
        )
    }
}