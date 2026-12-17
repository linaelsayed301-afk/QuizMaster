package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import kotlinx.coroutines.delay

import com.example.quizmaster.api.TakenManager
import com.example.quizmaster.ui.screens.SplashScreen
import com.example.quizmaster.ui.screens.LoginScreen
import com.example.quizmaster.ui.screens.RegisterScreen
import com.example.quizmaster.ui.screens.ProfileScreen
import com.example.quizmaster.ui.screens.AddressesScreen
import com.example.quizmaster.ui.screens.GradingResultsScreen
import com.example.quizmaster.ui.theme.QuizMasterTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var darkTheme by remember { mutableStateOf(false) }

            QuizMasterTheme(darkTheme = darkTheme) {

                val tokenManager = remember {
                    TakenManager(this@MainActivity)
                }

                var showSplash by remember { mutableStateOf(true) }
                var currentScreen by remember { mutableStateOf("login") }

                var userId by remember { mutableIntStateOf(0) }
                var userName by remember { mutableStateOf("") }
                var userEmail by remember { mutableStateOf("") }

                var previousScreen by remember {
                    mutableStateOf("profile")
                }

                LaunchedEffect(Unit) {
                    delay(1000)
                    showSplash = false
                }

                when {
                    showSplash -> SplashScreen()

                    currentScreen == "login" -> {
                        LoginScreen(
                            onRegisterClick = {
                                currentScreen = "register"
                            },
                            onLoginSuccess = { user ->
                                userId = user.id
                                userName = user.name
                                userEmail = user.email
                                currentScreen = "profile"
                            }
                        )
                    }

                    currentScreen == "register" -> {
                        RegisterScreen(
                            onBackToLogin = {
                                currentScreen = "login"
                            },
                            onRegisterSuccess = { _, _ ->
                                currentScreen = "login"
                            }
                        )
                    }

                    currentScreen == "profile" -> {
                        ProfileScreen(
                            userName = userName,
                            userEmail = userEmail,
                            darkTheme = darkTheme,
                            onThemeChange = {
                                darkTheme = it
                            },
                            onLogout = {
                                tokenManager.clearToken()
                                userId = 0
                                userName = ""
                                userEmail = ""
                                currentScreen = "login"
                            },
                            onSaveProfile = { name, email ->
                                userName = name
                                userEmail = email
                            },
                            onAddressClick = {
                                previousScreen = currentScreen
                                currentScreen = "addresses"
                            },
                            onGradingResultsClick = {
                                currentScreen = "gradingResults"
                            }
                        )
                    }

                    currentScreen == "addresses" -> {
                        AddressesScreen(
                            onBack = {
                                currentScreen = previousScreen
                            }
                        )
                    }

                    currentScreen == "gradingResults" -> {
                        GradingResultsScreen(
                            score = 0.0,
                            totalScore = 0.0,
                            canRetake = false,
                            onRetakeExam = {},
                            onDashboard = {
                                currentScreen = "profile"
                            }
                        )
                    }
                }
            }
        }
    }
}