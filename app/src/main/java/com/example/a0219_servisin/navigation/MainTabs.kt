package com.example.a0219_servisin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.a0219_servisin.ui.components.BrandBottomBar
import com.example.a0219_servisin.ui.components.NavItem
import com.example.a0219_servisin.ui.screens.AuthViewModel
import com.example.a0219_servisin.ui.screens.BookingListViewModel
import com.example.a0219_servisin.ui.screens.MyOrdersScreen
import com.example.a0219_servisin.ui.screens.ServiceHomeScreen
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

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            if (tab == 0) {
                ServiceHomeScreen(authViewModel, serviceViewModel, onLogout, onServiceClick)
            } else {
                MyOrdersScreen(authViewModel, bookingListViewModel, onLogout)
            }
        }
        BrandBottomBar(
            items = listOf(
                NavItem("Jasa", "\uD83D\uDD27"),
                NavItem("Pesanan", "\uD83D\uDCCB")
            ),
            selected = tab,
            onSelect = { tab = it }
        )
    }
}