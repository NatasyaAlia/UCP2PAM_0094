package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    data object Form : Screen("form?hewanId={hewanId}") {
        fun createAddRoute() = "form"
        fun createEditRoute(hewanId: Int) = "form?hewanId=$hewanId"
    }
}