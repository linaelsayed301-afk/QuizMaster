package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import kotlinx.coroutines.delay

import com.example.quizmaster.api.TokenManager
import com.example.quizmaster.ui.screens.SplashScreen
import com.example.quizmaster.ui.screens.LoginScreen
import com.example.quizmaster.ui.screens.RegisterScreen
import com.example.quizmaster.ui.screens.ProfileScreen
import com.example.quizmaster.ui.screens.AddressesScreen
import com.example.quizmaster.ui.theme.QuizMasterTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var darkTheme by remember { mutableStateOf(false) }

            QuizMasterTheme(darkTheme = darkTheme) {

                val tokenManager = remember {
                    TokenManager(this@MainActivity)
                }

                var showSplash by remember { mutableStateOf(true) }

                var currentScreen by remember {
                    mutableStateOf("login")
                }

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
                    showSplash -> {
                        SplashScreen()
                    }

                    currentScreen == "login" -> {
                        LoginScreen(
                            onRegisterClick = {
                                currentScreen = "register"
                            },
                            onLoginSuccess = { user ->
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
                            onRegisterSuccess = { name, email ->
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
                }
            }
        }
    }
}