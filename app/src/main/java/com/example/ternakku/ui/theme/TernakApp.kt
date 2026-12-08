package com.example.ternakku.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.navigation.Screen
import com.example.ternakku.ui.screen.DetailHewanScreen
import com.example.ternakku.ui.screen.FormHewanScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

@Composable
fun TernakApp(
    authViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.Factory),
    hewanViewModel: HewanViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val navController = rememberNavController()
    val savedToken by authViewModel.tokenState.collectAsState()

    val startDestination = if (!savedToken.isNullOrBlank()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onNavigateToAdd = {
                    navController.navigate(Screen.Form.createAddRoute())
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.Form.createEditRoute(id))
                }
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId == -1) null else rawId
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}