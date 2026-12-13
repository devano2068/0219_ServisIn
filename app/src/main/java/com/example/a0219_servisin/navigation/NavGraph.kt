package com.example.a0219_servisin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a0219_servisin.ui.screens.AuthViewModel
import com.example.a0219_servisin.ui.screens.LoginScreen
import com.example.a0219_servisin.ui.screens.RegisterScreen
import com.example.a0219_servisin.ui.screens.ServiceListScreen
import com.example.a0219_servisin.ui.screens.ServiceViewModel

@Composable
fun ServisInNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    serviceViewModel: ServiceViewModel = viewModel()
) {
    val navController = rememberNavController()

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
            ServiceListScreen(
                authViewModel = authViewModel,
                serviceViewModel = serviceViewModel,
                onLogout = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onServiceClick = { /* layar Pesan Jadwal di langkah berikutnya */ }
            )
        }
    }
}