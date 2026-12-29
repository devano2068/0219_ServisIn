package com.example.a0219_servisin.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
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
import com.example.a0219_servisin.ui.components.BrandBottomBar
import com.example.a0219_servisin.ui.components.BrandHeader
import com.example.a0219_servisin.ui.components.ConfirmDialog
import com.example.a0219_servisin.ui.components.DialogType
import com.example.a0219_servisin.ui.components.NavItem
import com.example.a0219_servisin.ui.components.ToastData
import com.example.a0219_servisin.ui.components.ToastHost
import com.example.a0219_servisin.ui.screens.AdminOrdersScreen
import com.example.a0219_servisin.ui.screens.AdminServicesScreen
import com.example.a0219_servisin.ui.screens.AdminViewModel
import com.example.a0219_servisin.ui.screens.AuthViewModel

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
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            BrandHeader(
                title = if (tab == 0) "Pesanan Masuk" else "Kelola Jasa & Harga",
                subtitle = if (tab == 0) "Panel Admin ServisIn" else "Atur jasa dan harga layanan",
                refreshing = state.loading,
                onLogout = { showLogout = true },
                onRefresh = { adminViewModel.loadAll() }
            )
            Box(Modifier.weight(1f)) {
                if (tab == 0) AdminOrdersScreen(state, adminViewModel)
                else AdminServicesScreen(state, adminViewModel)
            }
            BrandBottomBar(
                items = listOf(
                    NavItem("Pesanan", "\uD83D\uDCCB"),
                    NavItem("Jasa", "\uD83D\uDD27")
                ),
                selected = tab,
                onSelect = { tab = it }
            )
        }
        ToastHost(
            toast = toast,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            onDismiss = { adminViewModel.clearMessages() }
        )
    }
}