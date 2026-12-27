package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.ServiceItem
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.rupiah
import com.example.a0219_servisin.ui.components.supportMouseScroll
import com.example.a0219_servisin.ui.theme.BrandAmber
import com.example.a0219_servisin.ui.theme.BrandTeal
import com.example.a0219_servisin.ui.theme.BrandTealDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceListScreen(
    authViewModel: AuthViewModel,
    serviceViewModel: ServiceViewModel,
    onLogout: () -> Unit,
    onServiceClick: (Long) -> Unit = {}
) {
    val state by serviceViewModel.state.collectAsState()
    val nama by authViewModel.tokenManager.nama.collectAsState(initial = "")
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { serviceViewModel.load() }
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLogout)
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Anda perlu login kembali untuk menggunakan aplikasi.",
            confirmText = "Keluar",
            onConfirm = {
                showLogoutDialog = false
                authViewModel.logout(onLogout)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("ServisIn", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(
                        onClick = { showLogoutDialog = true },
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
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { GreetingBanner(nama ?: "") }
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
                                Button(onClick = { serviceViewModel.load() }) { Text("Muat ulang") }
                            }
                        }
                    }
                    state.items.isEmpty() -> {
                        item {
                            Box(
                                Modifier
                                    .fillParentMaxWidth()
                                    .height(200.dp),
                                Alignment.Center
                            ) {
                                Text("Belum ada jasa tersedia", color = Color(0xFF6B7280))
                            }
                        }
                    }
                    else -> {
                        items(state.items, key = { it.id_service }) { jasa ->
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                ServiceCard(jasa) { onServiceClick(jasa.id_service) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GreetingBanner(nama: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(BrandTeal, BrandTealDark)))
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column {
            Text(
                "Halo, $nama", color = Color.White,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
            )
            Text("Mau servis apa hari ini?", color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun ServiceCard(jasa: ServiceItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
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
                    jasa.nama_layanan.take(1).uppercase(),
                    color = BrandTeal,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(jasa.nama_layanan, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
                jasa.deskripsi?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandAmber.copy(alpha = 0.18f)
                    ) {
                        Text(
                            rupiah(jasa.harga),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    jasa.estimasi_menit?.let {
                        Spacer(Modifier.width(10.dp))
                        Text("\u00B1 $it menit", color = Color(0xFF6B7280),
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}