package com.example.a0219_servisin.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.a0219_servisin.ui.components.supportMouseScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.ServiceBody
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.data.model.TechnicianItem
import com.example.a0219_servisin.data.remote.RetrofitClient
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.StatusChip
import com.example.a0219_servisin.ui.components.bookingStatusStyle
import com.example.a0219_servisin.ui.components.paymentLabel
import com.example.a0219_servisin.ui.components.rupiah
import com.example.a0219_servisin.ui.components.tanggalIndo
import com.example.a0219_servisin.ui.theme.BrandTeal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.Calendar

// ===================== PESANAN MASUK =====================

@Composable
fun AdminOrdersContent(state: AdminUiState, vm: AdminViewModel) {
    var reviewTarget by remember { mutableStateOf<BookingItem?>(null) }
    var rejectTarget by remember { mutableStateOf<BookingItem?>(null) }
    var assignTarget by remember { mutableStateOf<BookingItem?>(null) }
    var scheduleTarget by remember { mutableStateOf<BookingItem?>(null) }
    var startTarget by remember { mutableStateOf<BookingItem?>(null) }
    var completeTarget by remember { mutableStateOf<BookingItem?>(null) }

    reviewTarget?.let { item ->
        val canVerify = item.transaction?.status_pembayaran == "WAITING_VERIFICATION"
        ReviewDialog(
            item = item,
            canVerify = canVerify,
            onConfirm = {
                item.transaction?.id_transaction?.let { vm.verify(it, "PAID") }
                reviewTarget = null
            },
            onReject = {
                rejectTarget = item
                reviewTarget = null
            },
            onDismiss = { reviewTarget = null }
        )
    }
    rejectTarget?.let { item ->
        ConfirmDialog(
            title = "Tolak pembayaran?",
            message = "Pelanggan perlu mengunggah ulang bukti pembayaran untuk pesanan ini.",
            confirmText = "Tolak",
            dismissText = "Batal",
            onConfirm = {
                item.transaction?.id_transaction?.let { vm.verify(it, "FAILED") }
                rejectTarget = null
            },
            onDismiss = { rejectTarget = null }
        )
    }
    assignTarget?.let { item ->
        AssignDialog(
            technicians = state.technicians.filter { it.status_ketersediaan == "AVAILABLE" },
            onAssign = { idTech ->
                vm.assign(item.id_booking, idTech)
                assignTarget = null
            },
            onDismiss = { assignTarget = null }
        )
    }
    startTarget?.let { item ->
        ConfirmDialog(
            title = "Mulai pengerjaan?",
            message = "${item.service?.nama_layanan ?: "Pesanan"} untuk ${item.user?.nama_lengkap ?: "pelanggan"} akan ditandai sedang dikerjakan.",
            confirmText = "Mulai",
            dismissText = "Batal",
            onConfirm = {
                vm.startWork(item.id_booking)
                startTarget = null
            },
            onDismiss = { startTarget = null }
        )
    }
    completeTarget?.let { item ->
        ConfirmDialog(
            title = "Tandai selesai?",
            message = "Pesanan ini akan ditandai selesai dan tidak dapat diubah lagi. Teknisi kembali tersedia.",
            confirmText = "Selesai",
            dismissText = "Batal",
            onConfirm = {
                vm.completeWork(item.id_booking)
                completeTarget = null
            },
            onDismiss = { completeTarget = null }
        )
    }
    scheduleTarget?.let { item ->
        ScheduleDialog(
            item = item,
            onSave = { tanggal, jam ->
                vm.reschedule(item.id_booking, tanggal, jam)
                scheduleTarget = null
            },
            onDismiss = { scheduleTarget = null }
        )
    }

    val listState = rememberLazyListState()
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().supportMouseScroll(listState),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${state.bookings.size} pesanan", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { vm.loadAll() }) { Text("Muat Ulang") }
                }
            }
            when {
                state.loading && state.bookings.isEmpty() -> {
                    item {
                        Box(Modifier.fillParentMaxWidth().height(300.dp), Alignment.Center) {
                            CircularProgressIndicator(color = BrandTeal)
                        }
                    }
                }
                state.error != null && state.bookings.isEmpty() -> {
                    item {
                        Column(
                            Modifier.fillParentMaxWidth().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.error, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { vm.loadAll() }) { Text("Muat ulang") }
                        }
                    }
                }
                state.bookings.isEmpty() -> {
                    item {
                        Box(Modifier.fillParentMaxWidth().height(200.dp), Alignment.Center) {
                            Text("Belum ada pesanan masuk", color = Color(0xFF6B7280))
                        }
                    }
                }
                else -> {
                    items(state.bookings, key = { it.id_booking }) { item ->
                        AdminOrderCard(
                            item = item,
                            busy = state.busy,
                            onReview = { reviewTarget = item },
                            onAssign = { assignTarget = item },
                            onSchedule = { scheduleTarget = item },
                        onStart = { startTarget = item },
                        onComplete = { completeTarget = item }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    item: BookingItem,
    busy: Boolean,
    onReview: () -> Unit,
    onAssign: () -> Unit,
    onSchedule: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit
) {
    val (label, bg, fg) = bookingStatusStyle(item.status_booking)
    val payStatus = item.transaction?.status_pembayaran
    val sudahAdaTeknisi = item.technician?.nama_teknisi != null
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
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.user?.nama_lengkap ?: "Pelanggan", fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    item.user?.no_hp?.let {
                        Text(it, color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
                    }
                }
                StatusChip(label, bg, fg)
            }
            Spacer(Modifier.height(8.dp))
            Text(item.service?.nama_layanan ?: "Jasa", fontWeight = FontWeight.Bold)
            Text("${tanggalIndo(item.tanggal_servis)}, pukul ${item.jam_servis.take(5)}",
                style = MaterialTheme.typography.bodyMedium)
            Text(item.alamat_servis, color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
            item.catatan?.takeIf { it.isNotBlank() }?.let {
                Text("Catatan: $it", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Text(rupiah(item.total_biaya), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall)
            Text("Pembayaran: ${paymentLabel(payStatus)}", style = MaterialTheme.typography.bodySmall)
            item.technician?.nama_teknisi?.let {
                Text("Teknisi: $it", style = MaterialTheme.typography.bodySmall)
            }

            if (item.transaction != null) {
                Spacer(Modifier.height(12.dp))
                if (payStatus == "WAITING_VERIFICATION") {
                    Button(onClick = onReview, enabled = !busy) { Text("Verifikasi Pembayaran") }
                } else {
                    OutlinedButton(onClick = onReview) { Text("Lihat Bukti") }
                }
            }
            if (item.status_booking == "CONFIRMED" && sudahAdaTeknisi) {
                Spacer(Modifier.height(8.dp))
                Button(onClick = onStart, enabled = !busy) { Text("Mulai Dikerjakan") }
            }
            if (item.status_booking == "IN_PROGRESS") {
                Spacer(Modifier.height(8.dp))
                Button(onClick = onComplete, enabled = !busy) { Text("Tandai Selesai") }
            }
            val bisaTugaskan = item.status_booking == "CONFIRMED" && !sudahAdaTeknisi
            val bisaAtur = item.status_booking == "PENDING" || item.status_booking == "CONFIRMED"
            if (bisaTugaskan || bisaAtur) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (bisaTugaskan) {
                        Button(onClick = onAssign, enabled = !busy) { Text("Tugaskan Teknisi") }
                    }
                    if (bisaAtur) {
                        TextButton(onClick = onSchedule, enabled = !busy) { Text("Atur Jadwal") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewDialog(
    item: BookingItem,
    canVerify: Boolean,
    onConfirm: () -> Unit,
    onReject: () -> Unit,
    onDismiss: () -> Unit
) {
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
        title = { Text("Verifikasi Pembayaran") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(item.user?.nama_lengkap ?: "Pelanggan", fontWeight = FontWeight.Bold)
                Text(item.service?.nama_layanan ?: "Jasa")
                Spacer(Modifier.height(8.dp))
                Text("Kode: ${trx?.kode_transaksi ?: "-"}")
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
        confirmButton = {
            if (canVerify) Button(onClick = onConfirm) { Text("Konfirmasi") }
            else Button(onClick = onDismiss) { Text("Tutup") }
        },
        dismissButton = if (canVerify) {
            {
                Row {
                    TextButton(
                        onClick = onReject,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Tolak") }
                    TextButton(onClick = onDismiss) { Text("Tutup") }
                }
            }
        } else null
    )
}

@Composable
private fun AssignDialog(
    technicians: List<TechnicianItem>,
    onAssign: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf<Long?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tugaskan Teknisi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (technicians.isEmpty()) {
                    Text("Belum ada teknisi yang tersedia.", color = Color(0xFF6B7280))
                }
                technicians.forEach { t ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = t.id_technician },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == t.id_technician, onClick = { selected = t.id_technician })
                        Column {
                            Text(t.nama_teknisi, fontWeight = FontWeight.Bold)
                            Text(t.spesialisasi ?: "-", color = Color(0xFF6B7280),
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { selected?.let(onAssign) }, enabled = selected != null) { Text("Tugaskan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun ScheduleDialog(
    item: BookingItem,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var tanggal by remember { mutableStateOf(item.tanggal_servis) }
    var jam by remember { mutableStateOf(item.jam_servis.take(5)) }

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
        title = { Text("Atur Jadwal") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tanggal, onValueChange = {}, readOnly = true,
                        label = { Text("Tanggal servis") }, modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihTanggal() })
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = jam, onValueChange = {}, readOnly = true,
                        label = { Text("Jam servis") }, modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable { pilihJam() })
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(tanggal, jam) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// ===================== KELOLA JASA & HARGA =====================

@Composable
fun AdminServicesContent(state: AdminUiState, vm: AdminViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var formTarget by remember { mutableStateOf<ServiceItem?>(null) }
    var deleteTarget by remember { mutableStateOf<ServiceItem?>(null) }

    if (showForm) {
        ServiceFormDialog(
            existing = formTarget,
            onDismiss = { showForm = false },
            onSave = { body ->
                val target = formTarget
                if (target == null) vm.createService(body) else vm.updateService(target.id_service, body)
                showForm = false
            }
        )
    }
    deleteTarget?.let { item ->
        ConfirmDialog(
            title = "Hapus jasa?",
            message = "${item.nama_layanan} akan dihapus. Jasa yang masih dipakai pesanan aktif tidak dapat dihapus.",
            confirmText = "Hapus",
            dismissText = "Batal",
            onConfirm = {
                vm.deleteService(item.id_service)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }

    val listState = rememberLazyListState()
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().supportMouseScroll(listState),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${state.services.size} jasa", fontWeight = FontWeight.Bold)
                    Button(onClick = {
                        formTarget = null
                        showForm = true
                    }) { Text("Tambah Jasa") }
                }
            }
            when {
                state.loading && state.services.isEmpty() -> {
                    item {
                        Box(Modifier.fillParentMaxWidth().height(300.dp), Alignment.Center) {
                            CircularProgressIndicator(color = BrandTeal)
                        }
                    }
                }
                state.services.isEmpty() -> {
                    item {
                        Box(Modifier.fillParentMaxWidth().height(200.dp), Alignment.Center) {
                            Text("Belum ada jasa. Tekan Tambah Jasa.", color = Color(0xFF6B7280))
                        }
                    }
                }
                else -> {
                    items(state.services, key = { it.id_service }) { item ->
                        AdminServiceCard(
                            item = item,
                            busy = state.busy,
                            onEdit = {
                                formTarget = item
                                showForm = true
                            },
                            onDelete = { deleteTarget = item }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminServiceCard(
    item: ServiceItem,
    busy: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val aktif = item.is_active != false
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
                Text(item.nama_layanan, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (aktif) StatusChip("Aktif", Color(0xFFDCFCE7), Color(0xFF166534))
                else StatusChip("Nonaktif", Color(0xFFE5E7EB), Color(0xFF374151))
            }
            item.deskripsi?.takeIf { it.isNotBlank() }?.let {
                Text(it, color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Text(rupiah(item.harga), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall)
            item.estimasi_menit?.let {
                Text("ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â± $it menit", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit, enabled = !busy) { Text("Ubah") }
                TextButton(
                    onClick = onDelete,
                    enabled = !busy,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Hapus") }
            }
        }
    }
}

@Composable
private fun ServiceFormDialog(
    existing: ServiceItem?,
    onDismiss: () -> Unit,
    onSave: (ServiceBody) -> Unit
) {
    var nama by remember { mutableStateOf(existing?.nama_layanan ?: "") }
    var deskripsi by remember { mutableStateOf(existing?.deskripsi ?: "") }
    var harga by remember {
        mutableStateOf(existing?.harga?.toDoubleOrNull()?.toLong()?.toString() ?: "")
    }
    var estimasi by remember { mutableStateOf(existing?.estimasi_menit?.toString() ?: "") }
    var aktif by remember { mutableStateOf(existing?.is_active ?: true) }
    var warn by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Tambah Jasa" else "Ubah Jasa") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = nama, onValueChange = { nama = it },
                    label = { Text("Nama layanan") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = deskripsi, onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi") }, minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = harga, onValueChange = { harga = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga (Rp)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = estimasi, onValueChange = { estimasi = it.filter { c -> c.isDigit() } },
                    label = { Text("Estimasi (menit)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = aktif, onCheckedChange = { aktif = it })
                    Spacer(Modifier.width(8.dp))
                    Text(if (aktif) "Ditampilkan ke pelanggan" else "Disembunyikan dari pelanggan")
                }
                warn?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val h = harga.toDoubleOrNull()
                if (nama.isBlank() || h == null) {
                    warn = "Nama layanan dan harga wajib diisi"
                } else {
                    onSave(
                        ServiceBody(
                            nama_layanan = nama.trim(),
                            deskripsi = deskripsi.trim().ifBlank { null },
                            harga = h,
                            estimasi_menit = estimasi.toIntOrNull(),
                            is_active = aktif
                        )
                    )
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}