package com.example.a0219_servisin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.a0219_servisin.ui.screens.AuthViewModel
import com.example.a0219_servisin.ui.screens.BookingListScreen
import com.example.a0219_servisin.ui.screens.BookingListViewModel
import com.example.a0219_servisin.ui.screens.ServiceListScreen
import com.example.a0219_servisin.ui.screens.ServiceViewModel

@Composable
fun MainTabs(
    authViewModel: AuthViewModel,
    serviceViewModel: ServiceViewModel,
    bookingListViewModel: BookingListViewModel,
    onLogout: () -> Unit,
    onServiceClick: (Long) -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Text("🔧") },
                    label = { Text("Jasa") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Text("📋") },
                    label = { Text("Pesanan") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            if (tab == 0) {
                ServiceListScreen(
                    authViewModel = authViewModel,
                    serviceViewModel = serviceViewModel,
                    onLogout = onLogout,
                    onServiceClick = onServiceClick
                )
            } else {
                BookingListScreen(
                    authViewModel = authViewModel,
                    viewModel = bookingListViewModel,
                    onLogout = onLogout
                )
            }
        }
    }
}