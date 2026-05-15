package com.shaalevikas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shaalevikas.app.ui.MainScreen
import com.shaalevikas.app.ui.screens.LoginScreen
import com.shaalevikas.app.ui.theme.ShaaleVikasTheme
import com.shaalevikas.app.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShaaleVikasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: AppViewModel = viewModel()
                    val currentUser by viewModel.currentUser.collectAsState()

                    if (currentUser == null) {
                        LoginScreen(viewModel = viewModel, onLoginSuccess = { /* state updates automatically */ })
                    } else {
                        MainScreen(viewModel = viewModel, onLogout = { viewModel.logout() })
                    }
                }
            }
        }
    }
}
