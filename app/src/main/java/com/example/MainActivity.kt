package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.TranslateViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            var darkThemeOverride by remember { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = darkThemeOverride ?: isSystemInDarkTheme()

            MyApplicationTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val translateViewModel: TranslateViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable("translate") {
                            TranslateScreen(
                                viewModel = translateViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("calculator") {
                            CalculatorScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("recorder") {
                            RecorderScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("photos") {
                            PhotosScreen(
                                onNavigateToTranslate = { navController.navigate("translate") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                darkTheme = useDarkTheme,
                                onDarkThemeChange = { darkThemeOverride = it },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
