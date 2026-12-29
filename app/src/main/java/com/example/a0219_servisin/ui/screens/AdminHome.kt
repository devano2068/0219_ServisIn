package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.ui.components.*
import com.example.a0219_servisin.ui.theme.BrandTeal

@Composable
private fun StatCard(label: String, value: Int, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Column(
            Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$value", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, fontSize = 10.sp, color = Color(0xFF6B7280), textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

// ---------------------------------------------------------------- PESANAN MASUK

@Composable
fun AdminOrdersScreen(state: AdminUiState, vm: AdminViewModel) {
    var filter by rememberSaveable { mutableStateOf("ALL") }
    var reviewTarget by remember { mutableStateOf<BookingItem?>(null) }
    var rejectTarget by remember { mutableStateOf<BookingItem?>(null) }
    var assignTarget by remember { mutableStateOf<BookingItem?>(null) }
    var scheduleTarget by remember { mutableStateOf<BookingItem?>(null) }
    var startTarget by remember { mutableStateOf<BookingItem?>(null) }
    var completeTarget by remember { mutableStateOf<BookingItem?>(null) }

    reviewTarget?.let { item ->
        ReviewDialog(
            item = item,
            canVerify = item.transaction?.status_pembayaran == "WAITING_VERIFICATION",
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

    val filters = listOf(
        "ALL" to "Semua", "PENDING" to "Menunggu", "CONFIRMED" to "Dikonfirmasi",
        "IN_PROGRESS" to "Dikerjakan", "COMPLETED" to "Selesai", "CANCELLED" to "Dibatalkan"
    )
    val visible = if (filter == "ALL") state.bookings else state.bookings.filter { it.status_booking == filter }
    val perluVerif = state.bookings.count { it.transaction?.status_pembayaran == "WAITING_VERIFICATION" }
    val err = state.error

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard("Perlu verifikasi", perluVerif, Color(0xFFD97706), Modifier.weight(1f))
            StatCard("Dikonfirmasi", state.bookings.count { it.status_booking == "CONFIRMED" }, BrandTeal, Modifier.weight(1f))
            StatCard("Dikerjakan", state.bookings.count { it.status_booking == "IN_PROGRESS" }, Color(0xFF4F46E5), Modifier.weight(1f))
            StatCard("Selesai", state.bookings.count { it.status_booking == "COMPLETED" }, Color(0xFF16A34A), Modifier.weight(1f))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { (kode, label) ->
                val n = if (kode == "ALL") state.bookings.size else state.bookings.count { it.status_booking == kode }
                FilterPill("$label ($n)", filter == kode) { filter = kode }
            }
        }
        AppRefreshBox(
            refreshing = state.loading,
            onRefresh = { vm.loadAll() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    state.loading && state.bookings.isEmpty() -> item { LoadingBlock() }
                    err != null && state.bookings.isEmpty() -> item { ErrorBlock(err) { vm.loadAll() } }
                    visible.isEmpty() -> item {
                        EmptyState(
                            if (state.bookings.isEmpty()) "Belum ada pesanan masuk" else "Tidak ada pesanan pada status ini",
                            "Tarik layar ke bawah untuk memuat ulang."
                        )
                    }
                    else -> items(visible, key = { it.id_booking }) { item ->
                        AdminOrderTile(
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
private fun AdminOrderTile(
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
    val (pbg, pfg) = paymentStyle(payStatus)
    val adaTeknisi = item.technician?.nama_teknisi != null
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(fg))
            Column(Modifier.weight(1f).padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.user?.nama_lengkap ?: "Pelanggan",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827)
                        )
                        item.user?.no_hp?.let { Text(it, color = Color(0xFF6B7280), fontSize = 12.sp) }
                    }
                    StatusChip(label, bg, fg)
                }
                Spacer(Modifier.height(8.dp))
                Text(item.service?.nama_layanan ?: "Jasa", fontWeight = FontWeight.Bold, color = BrandTeal)
                InfoLine("Jadwal", "${tanggalIndo(item.tanggal_servis)} - ${item.jam_servis.take(5)}")
                InfoLine("Alamat", item.alamat_servis)
                item.catatan?.takeIf { it.isNotBlank() }?.let { InfoLine("Catatan", it) }
                item.technician?.nama_teknisi?.let { InfoLine("Teknisi", it) }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE5E7EB)))
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(rupiah(item.total_biaya), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = BrandTeal)
                    StatusChip(paymentLabel(payStatus), pbg, pfg)
                }

                val adaAksiUtama = item.transaction != null ||
                    (item.status_booking == "CONFIRMED") || item.status_booking == "IN_PROGRESS"
                if (adaAksiUtama) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (payStatus == "WAITING_VERIFICATION") {
                            Button(onClick = onReview, enabled = !busy) { Text("Verifikasi") }
                        } else if (item.transaction != null) {
                            OutlinedButton(onClick = onReview) { Text("Lihat Bukti") }
                        }
                        if (item.status_booking == "CONFIRMED" && !adaTeknisi) {
                            Button(onClick = onAssign, enabled = !busy) { Text("Tugaskan") }
                        }
                        if (item.status_booking == "CONFIRMED" && adaTeknisi) {
                            Button(onClick = onStart, enabled = !busy) { Text("Mulai") }
                        }
                        if (item.status_booking == "IN_PROGRESS") {
                            Button(onClick = onComplete, enabled = !busy) { Text("Tandai Selesai") }
                        }
                    }
                }
                if (item.status_booking == "PENDING" || item.status_booking == "CONFIRMED") {
                    TextButton(onClick = onSchedule, enabled = !busy) { Text("Atur Jadwal") }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- KELOLA JASA

@Composable
fun AdminServicesScreen(state: AdminUiState, vm: AdminViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var formTarget by remember { mutableStateOf<ServiceItem?>(null) }
    var deleteTarget by remember { mutableStateOf<ServiceItem?>(null) }
    val err = state.error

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

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${state.services.size} jasa terdaftar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(onClick = {
                formTarget = null
                showForm = true
            }) { Text("Tambah Jasa") }
        }
        AppRefreshBox(
            refreshing = state.loading,
            onRefresh = { vm.loadAll() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    state.loading && state.services.isEmpty() -> item { LoadingBlock() }
                    err != null && state.services.isEmpty() -> item { ErrorBlock(err) { vm.loadAll() } }
                    state.services.isEmpty() -> item {
                        EmptyState("Belum ada jasa", "Tekan Tambah Jasa untuk membuat jasa pertama.")
                    }
                    else -> items(state.services, key = { it.id_service }) { item ->
                        AdminServiceTile(
                            item = item,
                            index = state.services.indexOf(item),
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
private fun AdminServiceTile(
    item: ServiceItem,
    index: Int,
    busy: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val aktif = item.is_active != false
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(avatarColor(index)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        item.nama_layanan.take(1).uppercase(),
                        color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.nama_layanan, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                    item.deskripsi?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Color(0xFF6B7280), fontSize = 12.sp, maxLines = 2)
                    }
                }
                if (aktif) StatusChip("Aktif", Color(0xFFDCFCE7), Color(0xFF166534))
                else StatusChip("Nonaktif", Color(0xFFE5E7EB), Color(0xFF374151))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(rupiah(item.harga), Color(0xFFFEF3C7), Color(0xFF92400E))
                item.estimasi_menit?.let {
                    Spacer(Modifier.width(8.dp))
                    StatusChip("$it menit", Color(0xFFF3F4F6), Color(0xFF4B5563))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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