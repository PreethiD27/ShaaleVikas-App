package com.shaalevikas.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shaalevikas.app.ui.components.BottomNavigationBar
import com.shaalevikas.app.ui.navigation.Screen
import com.shaalevikas.app.ui.screens.*
import com.shaalevikas.app.viewmodel.AppViewModel

@Composable
fun MainScreen(viewModel: AppViewModel, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val user by viewModel.currentUser.collectAsState()
    val isAdmin = user?.role == "headmaster"
    val needs by viewModel.needs.collectAsState()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, isAdmin = isAdmin)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(needs = needs, isAdmin = isAdmin)
            }
            composable(Screen.AddNeed.route) {
                AddNeedScreen(viewModel = viewModel, onNeedAdded = { navController.navigate(Screen.Dashboard.route) })
            }
            composable(Screen.Alumni.route) {
                if (isAdmin) AlumniManagementScreen(viewModel) else HallOfFameScreen(viewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = viewModel, onLogout = onLogout)
            }
        }
    }
}
