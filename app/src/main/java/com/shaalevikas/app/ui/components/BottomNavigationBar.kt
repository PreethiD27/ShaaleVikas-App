package com.shaalevikas.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.shaalevikas.app.ui.navigation.Screen

@Composable
fun BottomNavigationBar(navController: NavController, isAdmin: Boolean) {

    val items = mutableListOf<Pair<Screen, ImageVector>>(
        Screen.Dashboard to Icons.Default.Home
    )

    if (isAdmin) {
        items.add(Screen.AddNeed to Icons.Default.AddCircle)
    }

    items.add(Screen.Alumni to Icons.Default.Star)
    items.add(Screen.Profile to Icons.Default.AccountCircle)

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {

        val navBackStackEntry = navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry.value?.destination?.route

        items.forEach { (screen, icon) ->

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = screen.label
                    )
                },

                label = {
                    Text(screen.label)
                },

                selected = currentRoute == screen.route,

                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}