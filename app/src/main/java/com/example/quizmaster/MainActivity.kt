package com.example.quizmaster

import com.example.quizmaster.ui.screens.SplashScreen
import com.example.quizmaster.ui.screens.LoginScreen
import com.example.quizmaster.ui.screens.RegisterScreen
import com.example.quizmaster.ui.screens.ProfileScreen
import com.example.quizmaster.ui.screens.AddressesScreen
import com.example.quizmaster.ui.theme.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.quizmaster.ui.theme.QuizMasterTheme




class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var darkTheme by remember {mutableStateOf(false)}

            QuizMasterTheme(darkTheme=darkTheme) {

                var showSplash by remember { mutableStateOf(true) }
                var currentScreen by remember {
                    mutableStateOf("login") }
                var userName by remember { mutableStateOf("") }
                var userEmail by remember { mutableStateOf("") }
                var perviousScreen by remember { mutableStateOf("profile") }

                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(1000)
                    showSplash = false
                }

                when {
                    showSplash -> SplashScreen()

                    currentScreen == "login" -> {
                        LoginScreen(
                            onRegisterClick = {
                                currentScreen = "register"
                            },
                            onLoginSuccess = {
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
                                userName = name
                                userEmail = email
                                currentScreen = "profile"
                            }
                        )
                    }

                    currentScreen == "profile" -> {
                        ProfileScreen(
                            userName = userName,
                            userEmail = userEmail,
                            darkTheme = darkTheme,
                            onThemeChange = {darkTheme=it},
                            onLogout = {
                                currentScreen = "login"
                            },
                            onSaveProfile = { name, email ->
                                userName = name
                                userEmail = email
                            },
                            onAddressClick = {
                                perviousScreen = currentScreen
                                currentScreen = "addresses"
                            }
                        )
                    }
                    currentScreen == "addresses"->{
                        AddressesScreen(
                            onBack = {
                                currentScreen = perviousScreen
                            }
                            )
                        }
                    }
                }

        }
    }
}





