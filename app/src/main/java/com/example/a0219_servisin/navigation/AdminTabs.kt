package com.example.a0219_servisin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.screens.AdminOrdersContent
import com.example.a0219_servisin.ui.screens.AdminServicesContent
import com.example.a0219_servisin.ui.screens.AdminViewModel
import com.example.a0219_servisin.ui.screens.AuthViewModel
import com.example.a0219_servisin.ui.theme.BrandTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTabs(
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    onLogout: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()
    var tab by rememberSaveable { mutableStateOf(0) }
    var showLogout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { adminViewModel.loadAll() }
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) authViewModel.logout(onLogout)
    }

    val toast = when {
        state.successMessage != null -> ToastData(DialogType.SUCCESS, "Berhasil", state.successMessage!!)
        state.actionError != null -> ToastData(DialogType.ERROR, "Gagal", state.actionError!!)
        else -> null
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
                    title = {
                        Text(
                            if (tab == 0) "Pesanan Masuk" else "Kelola Jasa & Harga",
                            fontWeight = FontWeight.Bold
                        )
                    },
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
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = { Text("📋") },
                        label = { Text("Pesanan") }
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Text("🔧") },
                        label = { Text("Jasa") }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                if (tab == 0) AdminOrdersContent(state, adminViewModel)
                else AdminServicesContent(state, adminViewModel)
            }
        }

        ToastHost(
            toast = toast,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = { adminViewModel.clearMessages() }
        )
    }
}