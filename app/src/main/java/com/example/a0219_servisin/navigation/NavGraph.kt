package com.example.a0219_servisin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0219_servisin.ui.screens.AdminViewModel
import com.example.a0219_servisin.ui.screens.AuthViewModel
import com.example.a0219_servisin.ui.screens.BookingFormScreen
import com.example.a0219_servisin.ui.screens.BookingListViewModel
import com.example.a0219_servisin.ui.screens.BookingViewModel
import com.example.a0219_servisin.ui.screens.LoginScreen
import com.example.a0219_servisin.ui.screens.RegisterScreen
import com.example.a0219_servisin.ui.screens.ServiceViewModel

@Composable
fun ServisInNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    serviceViewModel: ServiceViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel(),
    bookingListViewModel: BookingListViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val navController = rememberNavController()
    val serviceState by serviceViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        if (authViewModel.hasSession()) {
            navController.navigate("home") { popUpTo("login") { inclusive = true } }
        }
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                },
                onGoToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable("home") {
            val role by authViewModel.tokenManager.role.collectAsState(initial = null)
            val keLogin = {
                navController.navigate("login") { popUpTo("home") { inclusive = true } }
                Unit
            }
            when (role) {
                null -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                "ADMIN" -> AdminTabs(
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel,
                    onLogout = keLogin
                )
                else -> MainTabs(
                    authViewModel = authViewModel,
                    serviceViewModel = serviceViewModel,
                    bookingListViewModel = bookingListViewModel,
                    onLogout = keLogin,
                    onServiceClick = { id -> navController.navigate("booking/$id") }
                )
            }
        }
        composable(
            route = "booking/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            val service = serviceState.items.firstOrNull { it.id_service == id }
            if (service == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                BookingFormScreen(
                    service = service,
                    viewModel = bookingViewModel,
                    onBack = { navController.popBackStack() },
                    onFinished = { navController.popBackStack() },
                    onSessionExpired = {
                        authViewModel.logout {
                            navController.navigate("login") {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}