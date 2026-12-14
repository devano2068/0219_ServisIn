package com.example.a0219_servisin.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.StatusChip
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.components.bookingStatusStyle
import com.example.a0219_servisin.ui.components.paymentLabel
import com.example.a0219_servisin.ui.components.rupiah
import com.example.a0219_servisin.ui.components.tanggalIndo
import com.example.a0219_servisin.ui.theme.BrandTeal
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingListScreen(
    authViewModel: AuthViewModel,
    viewModel: BookingListViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var cancelTarget by remember { mutableStateOf<BookingItem?>(null) }
    var editTarget by remember { mutableStateOf<BookingItem?>(null) }
    var showLogout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLogout)
    }

    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Berhasil", state.successMessage!!)
        state.actionError != null -> ToastData(DialogType.ERROR, "Gagal", state.actionError!!)
        else -> null
    }

    cancelTarget?.let { item ->
        ConfirmDialog(
            title = "Batalkan pesanan?",
            message = "${item.service?.nama_layanan ?: "Pesanan"} pada ${tanggalIndo(item.tanggal_servis)} akan dibatalkan dan tidak dapat dipulihkan.",
            confirmText = "Batalkan",
            dismissText = "Tidak",
            onConfirm = {
                viewModel.cancel(item.id_booking)
                cancelTarget = null
            },
            onDismiss = { cancelTarget = null }
        )
    }
    editTarget?.let { item ->
        EditBookingDialog(
            item = item,
            onDismiss = { editTarget = null },
            onSave = { tanggal, jam, alamat, catatan ->
                viewModel.reschedule(item.id_booking, tanggal, jam, alamat, catatan)
                editTarget = null
            }
        )
    }
    if (showLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Anda perlu login kembali untuk menggunakan aplikasi.",
            confirmText = "Keluar",
            onConfirm = {
                showLogout = false
                authViewModel.logout(onLogout)
            },
            onDismiss = { showLogout = false }
        )
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text("Pesanan Saya", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        TextButton(
                            onClick = { showLogout = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                        ) { Text("Logout") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BrandTeal,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when {
                    state.loading && state.items.isEmpty() ->
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            CircularProgressIndicator(color = BrandTeal)
                        }
                    state.error != null -> Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.error!!, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.load() }) { Text("Muat ulang") }
                    }
                    state.items.isEmpty() -> Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Belum ada pesanan", fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                        Text("Pilih jasa di menu Jasa untuk membuat pesanan pertama Anda.",
                            color = Color(0xFF6B7280))
                    }
                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items, key = { it.id_booking }) { item ->
                            BookingCard(
                                item = item,
                                busy = state.busy,
                                onEdit = { editTarget = item },
                                onCancel = { cancelTarget = item }
                            )
                        }
                    }
                }
            }
        }

        ToastHost(
            toast = toast,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = { viewModel.clearMessages() }
        )
    }
}

@Composable
private fun BookingCard(
    item: BookingItem,
    busy: Boolean,
    onEdit: () -> Unit,
    onCancel: () -> Unit
) {
    val (label, bg, fg) = bookingStatusStyle(item.status_booking)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.service?.nama_layanan ?: "Jasa",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(label, bg, fg)
            }
            Spacer(Modifier.height(8.dp))
            Text("${tanggalIndo(item.tanggal_servis)}, pukul ${item.jam_servis.take(5)}",
                style = MaterialTheme.typography.bodyMedium)
            Text(item.alamat_servis, color = Color(0xFF6B7280),
                style = MaterialTheme.typography.bodySmall)
            item.catatan?.takeIf { it.isNotBlank() }?.let {
                Text("Catatan: $it", color = Color(0xFF6B7280),
                    style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Text(rupiah(item.total_biaya), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall)
            Text("Pembayaran: ${paymentLabel(item.transaction?.status_pembayaran)}",
                style = MaterialTheme.typography.bodySmall)
            item.technician?.nama_teknisi?.let {
                Text("Teknisi: $it", style = MaterialTheme.typography.bodySmall)
            }

            if (item.status_booking == "PENDING") {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit, enabled = !busy) { Text("Ubah Jadwal") }
                    TextButton(
                        onClick = onCancel,
                        enabled = !busy,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text("Batalkan") }
                }
            }
        }
    }
}

@Composable
private fun EditBookingDialog(
    item: BookingItem,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var tanggal by remember { mutableStateOf(item.tanggal_servis) }
    var jam by remember { mutableStateOf(item.jam_servis.take(5)) }
    var alamat by remember { mutableStateOf(item.alamat_servis) }
    var catatan by remember { mutableStateOf(item.catatan ?: "") }

    fun pilihTanggal() {
        val p = tanggal.split("-")
        val c = Calendar.getInstance()
        val y = p.getOrNull(0)?.toIntOrNull() ?: c.get(Calendar.YEAR)
        val m = (p.getOrNull(1)?.toIntOrNull() ?: (c.get(Calendar.MONTH) + 1)) - 1
        val d = p.getOrNull(2)?.toIntOrNull() ?: c.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(
            context,
            { _, yy, mm, dd -> tanggal = String.format("%04d-%02d-%02d", yy, mm + 1, dd) },
            y, m, d
        ).apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
    }

    fun pilihJam() {
        val p = jam.split(":")
        TimePickerDialog(
            context,
            { _, h, mn -> jam = String.format("%02d:%02d", h, mn) },
            p.getOrNull(0)?.toIntOrNull() ?: 9,
            p.getOrNull(1)?.toIntOrNull() ?: 0,
            true
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Jadwal") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tanggal, onValueChange = {}, readOnly = true,
                        label = { Text("Tanggal servis") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihTanggal() })
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = jam, onValueChange = {}, readOnly = true,
                        label = { Text("Jam servis") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihJam() })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = alamat, onValueChange = { alamat = it },
                    label = { Text("Alamat lengkap") }, minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = catatan, onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") }, minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (alamat.isNotBlank()) onSave(tanggal, jam, alamat, catatan) }) {
                Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}