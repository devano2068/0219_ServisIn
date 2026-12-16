package com.example.a0219_servisin.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.remote.RetrofitClient
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.supportMouseScroll
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.StatusChip
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.components.bookingStatusStyle
import com.example.a0219_servisin.ui.components.paymentLabel
import com.example.a0219_servisin.ui.components.rupiah
import com.example.a0219_servisin.ui.components.tanggalIndo
import com.example.a0219_servisin.ui.theme.BrandTeal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.Calendar

private fun bisaDibayar(item: BookingItem): Boolean =
    item.status_booking == "PENDING" &&
        (item.transaction == null || item.transaction.status_pembayaran == "FAILED")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingListScreen(
    authViewModel: AuthViewModel,
    viewModel: BookingListViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var cancelTarget by remember { mutableStateOf<BookingItem?>(null) }
    var completeTarget by remember { mutableStateOf<BookingItem?>(null) }
    var editTarget by remember { mutableStateOf<BookingItem?>(null) }
    var payTarget by remember { mutableStateOf<BookingItem?>(null) }
    var proofTarget by remember { mutableStateOf<BookingItem?>(null) }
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
    payTarget?.let { item ->
        PaymentDialog(
            item = item,
            onDismiss = { payTarget = null },
            onSubmit = { metode, uri ->
                viewModel.pay(item.id_booking, metode, uri)
                payTarget = null
            }
        )
    }
    proofTarget?.let { item ->
        ProofDialog(item = item, onDismiss = { proofTarget = null })
    }
    completeTarget?.let { item ->
        ConfirmDialog(
            title = "Selesaikan servis ini?",
            message = "Tandai bahwa servis ${item.service?.nama_layanan ?: "ini"} telah selesai. Teknisi (${item.technician?.nama_teknisi ?: "teknisi"}) akan tersedia kembali untuk pesanan lain.",
            confirmText = "Selesai",
            dismissText = "Batal",
            onConfirm = {
                viewModel.complete(item.id_booking)
                completeTarget = null
            },
            onDismiss = { completeTarget = null }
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
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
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
            val listState = rememberLazyListState()
            Column(Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().supportMouseScroll(listState),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        state.loading && state.items.isEmpty() -> {
                            item {
                                Box(
                                    Modifier
                                        .fillParentMaxWidth()
                                        .height(300.dp),
                                    Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = BrandTeal)
                                }
                            }
                        }
                        state.error != null && state.items.isEmpty() -> {
                            item {
                                Column(
                                    Modifier
                                        .fillParentMaxWidth()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { viewModel.load() }) { Text("Muat ulang") }
                                }
                            }
                        }
                        state.items.isEmpty() -> {
                            item {
                                Column(
                                    Modifier
                                        .fillParentMaxWidth()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Belum ada pesanan", fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium)
                                    Text("Pilih jasa di menu Jasa untuk membuat pesanan pertama Anda.",
                                        color = Color(0xFF6B7280))
                                }
                            }
                        }
                        else -> {
                            items(state.items, key = { it.id_booking }) { item ->
                                BookingCard(
                                    item = item,
                                    busy = state.busy,
                                    onEdit = { editTarget = item },
                                    onCancel = { cancelTarget = item },
                                    onPay = { payTarget = item },
                                    onProof = { proofTarget = item },
                                    onComplete = { completeTarget = item }
                                )
                            }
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
    onCancel: () -> Unit,
    onPay: () -> Unit,
    onProof: () -> Unit,
    onComplete: () -> Unit
) {
    val (label, bg, fg) = bookingStatusStyle(item.status_booking)
    val dapatBayar = bisaDibayar(item)
    val dapatSelesai = item.status_booking == "CONFIRMED"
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

            val adaAksi = dapatBayar || dapatSelesai || item.transaction != null
            if (adaAksi) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (dapatBayar) {
                        Button(onClick = onPay, enabled = !busy) { Text("Bayar") }
                    }
                    if (dapatSelesai) {
                        Button(onClick = onComplete, enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)) {
                            Text("Selesaikan Servis")
                        }
                    }
                    if (item.transaction != null) {
                        OutlinedButton(onClick = onProof) { Text("Lihat Bukti") }
                    }
                }
            }
            if (dapatBayar) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onEdit, enabled = !busy) { Text("Ubah Jadwal") }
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
private fun PaymentDialog(
    item: BookingItem,
    onDismiss: () -> Unit,
    onSubmit: (String, Uri) -> Unit
) {
    val context = LocalContext.current
    var metode by remember { mutableStateOf("TRANSFER") }
    var uri by remember { mutableStateOf<Uri?>(null) }
    var warn by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { picked ->
        if (picked != null) {
            uri = picked
            warn = null
        }
    }

    val preview by produceState<Bitmap?>(initialValue = null, uri) {
        val u = uri
        value = if (u == null) null else withContext(Dispatchers.IO) {
            try {
                val o = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, o) }
            } catch (e: Exception) {
                null
            }
        }
    }

    val opsi = listOf("TRANSFER" to "Transfer Bank", "EWALLET" to "E-Wallet", "TUNAI" to "Tunai")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pembayaran") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Total pembayaran", color = Color(0xFF6B7280),
                    style = MaterialTheme.typography.bodySmall)
                Text(rupiah(item.total_biaya), fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                Text("Metode pembayaran", fontWeight = FontWeight.Bold)
                opsi.forEach { (kode, nama) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { metode = kode },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = metode == kode, onClick = { metode = kode })
                        Text(nama)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Bukti pembayaran", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                OutlinedButton(onClick = { picker.launch("image/*") }) {
                    Text(if (uri == null) "Pilih Foto Bukti" else "Ganti Foto")
                }
                preview?.let {
                    Spacer(Modifier.height(8.dp))
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Pratinjau bukti pembayaran",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)
                    )
                }
                warn?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val u = uri
                if (u == null) warn = "Pilih foto bukti pembayaran terlebih dahulu"
                else onSubmit(metode, u)
            }) { Text("Kirim") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun ProofDialog(item: BookingItem, onDismiss: () -> Unit) {
    val trx = item.transaction
    val path = trx?.bukti_lokal_path
    val hasil by produceState<Pair<Boolean, Bitmap?>>(initialValue = false to null, path) {
        value = if (path.isNullOrBlank()) true to null else withContext(Dispatchers.IO) {
            try {
                val url = RetrofitClient.BASE_URL + path.trimStart('/')
                true to URL(url).openStream().use { BitmapFactory.decodeStream(it) }
            } catch (e: Exception) {
                true to null
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bukti Transaksi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Kode: ${trx?.kode_transaksi ?: "-"}", fontWeight = FontWeight.Bold)
                Text("Metode: ${trx?.metode_pembayaran ?: "-"}")
                Text("Jumlah: ${trx?.jumlah_bayar?.let { rupiah(it) } ?: "-"}")
                Text("Status: ${paymentLabel(trx?.status_pembayaran)}")
                Spacer(Modifier.height(12.dp))
                val (selesai, bitmap) = hasil
                when {
                    !selesai -> CircularProgressIndicator(color = BrandTeal)
                    bitmap != null -> Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto bukti pembayaran",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)
                    )
                    else -> Text("Foto bukti tidak dapat dimuat.", color = Color(0xFF6B7280))
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Tutup") } }
    )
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