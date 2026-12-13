package com.example.a0219_servisin.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a0219_servisin.data.model.ServiceItem
import com.example.a0219_servisin.ui.components.ConfirmDialog
import java.text.NumberFormat
import java.util.Locale

private fun rupiah(harga: String): String {
    val angka = harga.toDoubleOrNull() ?: return "Rp $harga"
    return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(angka)
        .replace(",00", "")
}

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
        topBar = {
            TopAppBar(
                title = { Text("Daftar Jasa") },
                navigationIcon = {
                    TextButton(onClick = { showLogoutDialog = true }) { Text("Logout") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Text(
                "Halo, ${nama ?: ""}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { serviceViewModel.load() }) { Text("Muat ulang") }
                }
                state.items.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Belum ada jasa tersedia")
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items) { jasa ->
                        ServiceCard(jasa) { onServiceClick(jasa.id_service) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(jasa: ServiceItem, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(jasa.nama_layanan, style = MaterialTheme.typography.titleMedium)
            jasa.deskripsi?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(rupiah(jasa.harga), style = MaterialTheme.typography.titleSmall)
                jasa.estimasi_menit?.let { Text("± $it menit", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}