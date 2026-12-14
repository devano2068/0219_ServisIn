package com.example.a0219_servisin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
    bookingListViewModel: BookingListViewModel = viewModel()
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
            MainTabs(
                authViewModel = authViewModel,
                serviceViewModel = serviceViewModel,
                bookingListViewModel = bookingListViewModel,
                onLogout = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onServiceClick = { id -> navController.navigate("booking/$id") }
            )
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