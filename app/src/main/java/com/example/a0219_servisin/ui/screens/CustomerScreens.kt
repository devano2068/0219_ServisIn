package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0219_servisin.data.model.BookingItem
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.ui.components.*
import com.example.a0219_servisin.ui.theme.BrandTeal

// ---------------------------------------------------------------- JASA

@Composable
fun ServiceHomeScreen(
    authViewModel: AuthViewModel,
    serviceViewModel: ServiceViewModel,
    onLogout: () -> Unit,
    onServiceClick: (Long) -> Unit
) {
    val state by serviceViewModel.state.collectAsState()
    val nama by authViewModel.tokenManager.nama.collectAsState(initial = "")
    var showLogout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { serviceViewModel.load() }
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLogout)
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

    val err = state.error

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BrandHeader(
            title = "Halo, ${nama ?: ""}",
            subtitle = "Mau servis apa hari ini?",
            refreshing = state.loading,
            onLogout = { showLogout = true },
            onRefresh = { serviceViewModel.load() }
        )
        AppRefreshBox(
            refreshing = state.loading,
            onRefresh = { serviceViewModel.load() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    state.loading && state.items.isEmpty() -> item { LoadingBlock() }
                    err != null && state.items.isEmpty() -> item { ErrorBlock(err) { serviceViewModel.load() } }
                    state.items.isEmpty() -> item {
                        EmptyState(
                            "Belum ada jasa tersedia",
                            "Tarik layar ke bawah untuk memuat ulang."
                        )
                    }
                    else -> itemsIndexed(state.items, key = { _, jasa -> jasa.id_service }) { index, jasa ->
                        ServiceTile(jasa, index) { onServiceClick(jasa.id_service) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceTile(jasa: ServiceItem, index: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(avatarColor(index)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    jasa.nama_layanan.take(1).uppercase(),
                    color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(jasa.nama_layanan, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                jasa.deskripsi?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Color(0xFF6B7280), fontSize = 12.sp, maxLines = 2)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(rupiah(jasa.harga), Color(0xFFFEF3C7), Color(0xFF92400E))
                    jasa.estimasi_menit?.let {
                        Spacer(Modifier.width(8.dp))
                        StatusChip("$it menit", Color(0xFFF3F4F6), Color(0xFF4B5563))
                    }
                }
            }
            Box(
                Modifier.size(32.dp).background(BrandTeal.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("\u203A", color = BrandTeal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------------------------------------------------------------- PESANAN

private fun canPay(item: BookingItem): Boolean =
    item.status_booking == "PENDING" &&
        (item.transaction == null || item.transaction.status_pembayaran == "FAILED")

@Composable
fun MyOrdersScreen(
    authViewModel: AuthViewModel,
    viewModel: BookingListViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var filter by rememberSaveable { mutableStateOf("ALL") }
    var cancelTarget by remember { mutableStateOf<BookingItem?>(null) }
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
    proofTarget?.let { item -> ProofDialog(item = item, onDismiss = { proofTarget = null }) }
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

    val filters = listOf(
        "ALL" to "Semua", "PENDING" to "Menunggu", "CONFIRMED" to "Dikonfirmasi",
        "IN_PROGRESS" to "Dikerjakan", "COMPLETED" to "Selesai", "CANCELLED" to "Dibatalkan"
    )
    val visible = if (filter == "ALL") state.items else state.items.filter { it.status_booking == filter }
    val err = state.error

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            BrandHeader(
                title = "Pesanan Saya",
                subtitle = "${state.items.size} pesanan",
                refreshing = state.loading,
                onLogout = { showLogout = true },
                onRefresh = { viewModel.load() }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (kode, label) ->
                    val n = if (kode == "ALL") state.items.size else state.items.count { it.status_booking == kode }
                    FilterPill("$label ($n)", filter == kode) { filter = kode }
                }
            }
            AppRefreshBox(
                refreshing = state.loading,
                onRefresh = { viewModel.load() },
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        state.loading && state.items.isEmpty() -> item { LoadingBlock() }
                        err != null && state.items.isEmpty() -> item { ErrorBlock(err) { viewModel.load() } }
                        visible.isEmpty() -> item {
                            EmptyState(
                                if (state.items.isEmpty()) "Belum ada pesanan" else "Tidak ada pesanan pada status ini",
                                if (state.items.isEmpty()) "Pilih jasa di menu Jasa untuk membuat pesanan pertama Anda." else "Pilih filter lain di atas."
                            )
                        }
                        else -> items(visible, key = { it.id_booking }) { item ->
                            OrderTile(
                                item = item,
                                busy = state.busy,
                                onEdit = { editTarget = item },
                                onCancel = { cancelTarget = item },
                                onPay = { payTarget = item },
                                onProof = { proofTarget = item }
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
private fun OrderTile(
    item: BookingItem,
    busy: Boolean,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onPay: () -> Unit,
    onProof: () -> Unit
) {
    val (label, bg, fg) = bookingStatusStyle(item.status_booking)
    val (pbg, pfg) = paymentStyle(item.transaction?.status_pembayaran)
    val dapatBayar = canPay(item)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.service?.nama_layanan ?: "Jasa",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827),
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(label, bg, fg)
                }
                Spacer(Modifier.height(8.dp))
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
                    StatusChip(paymentLabel(item.transaction?.status_pembayaran), pbg, pfg)
                }
                if (dapatBayar || item.transaction != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (dapatBayar) Button(onClick = onPay, enabled = !busy) { Text("Bayar") }
                        if (item.transaction != null) OutlinedButton(onClick = onProof) { Text("Lihat Bukti") }
                    }
                }
                if (dapatBayar) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = onEdit, enabled = !busy) { Text("Ubah Jadwal") }
                        TextButton(
                            onClick = onCancel,
                            enabled = !busy,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Batalkan") }
                    }
                }
            }
        }
    }
}