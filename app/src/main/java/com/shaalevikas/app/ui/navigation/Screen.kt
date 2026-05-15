package com.shaalevikas.app.ui.navigation

sealed class Screen(val route: String, val label: String) {
    object Login : Screen("login", "Login")
    object Dashboard : Screen("dashboard", "Needs")
    object AddNeed : Screen("add_need", "Add")
    object Alumni : Screen("alumni", "Alumni")
    object Profile : Screen("profile", "Profile")
}
