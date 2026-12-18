package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.delay
import com.example.quizmaster.api.TokenManager
import com.example.quizmaster.ui.screens.SplashScreen
import com.example.quizmaster.ui.screens.LoginScreen
import com.example.quizmaster.ui.screens.RegisterScreen
import com.example.quizmaster.ui.screens.ProfileScreen
import com.example.quizmaster.ui.screens.AddressesScreen
import com.example.quizmaster.ui.screens.SettingsScreen
import com.example.quizmaster.ui.screens.StudentDashboard
import com.example.quizmaster.ui.screens.InstructorDashboard
import com.example.quizmaster.ui.theme.QuizMasterTheme
import com.example.quizmaster.navigation.AppNavigation
import com.example.quizmaster.ui.quizStudent.StudentQuizFlow
import androidx.activity.compose.BackHandler
import com.example.quizmaster.ui.screens.GradingResultsScreen
val LocalAppLanguage = compositionLocalOf { "en" }
val LocalChangeAppLanguage = compositionLocalOf<(String) -> Unit> { {} }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val appPreferences = remember {
                getSharedPreferences("app_settings", MODE_PRIVATE)
            }

            var darkTheme by remember {
                mutableStateOf(
                    appPreferences.getBoolean("dark_theme", false)
                )
            }

            var language by remember {
                mutableStateOf(
                    appPreferences.getString("language", "en") ?: "en"
                )
            }

            val changeLanguage: (String) -> Unit = { newLanguage ->
                if (newLanguage == "ar" || newLanguage == "en") {
                    language = newLanguage
                    appPreferences.edit()
                        .putString("language", newLanguage)
                        .apply()
                }
            }

            val layoutDirection =
                if (language == "ar") LayoutDirection.Rtl
                else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection,
                LocalAppLanguage provides language,
                LocalChangeAppLanguage provides changeLanguage
            ) {

                QuizMasterTheme(darkTheme = darkTheme) {

                    val tokenManager = remember {
                        TokenManager(this@MainActivity)
                    }

                    var showSplash by remember {
                        mutableStateOf(true)
                    }

                    var currentScreen by remember {
                        mutableStateOf("login")
                    }

                    var userName by remember { mutableStateOf("") }
                    var userEmail by remember { mutableStateOf("") }
                    var userRole by remember { mutableStateOf("Student") }

                    var previousScreen by remember {
                        mutableStateOf("student")
                    }
                    BackHandler(enabled = currentScreen != "login") {
                        when (currentScreen) {
                            "register" -> currentScreen = "login"
                            "student", "instructor" -> currentScreen = "login"
                            "availableQuizzes" -> currentScreen = "student"
                            "manageQuizzes" -> currentScreen = "instructor"
                            "profile" -> currentScreen = previousScreen
                            "addresses", "settings" -> currentScreen = previousScreen
                            else -> currentScreen = "login"
                        }
                    }

                    var showFeatureDialog by remember {
                        mutableStateOf(false)
                    }

                    var featureTitle by remember {
                        mutableStateOf("")
                    }

                    LaunchedEffect(Unit) {
                        delay(1000)
                        showSplash = false
                    }

                    when (currentScreen) {

                        "login" -> {
                            if (showSplash) {
                                SplashScreen()
                            } else {
                                LoginScreen(
                                    onRegisterClick = {
                                        currentScreen = "register"
                                    },
                                    onLoginSuccess = { user ->

                                        userName = user.name
                                        userEmail = user.email

                                        user.language?.let { savedLanguage ->
                                            if (
                                                savedLanguage == "ar" ||
                                                savedLanguage == "en"
                                            ) {
                                                changeLanguage(savedLanguage)
                                            }
                                        }

                                        userRole =
                                            if (
                                                user.role.equals(
                                                    "Instructor",
                                                    ignoreCase = true
                                                ) ||
                                                user.role.equals(
                                                    "Teacher",
                                                    ignoreCase = true
                                                )
                                            ) {
                                                "Instructor"
                                            } else {
                                                "Student"
                                            }

                                        currentScreen =
                                            if (userRole == "Instructor") {
                                                "instructor"
                                            } else {
                                                "student"
                                            }
                                    }
                                )
                            }
                        }

                        "register" -> {
                            RegisterScreen(
                                onBackToLogin = {
                                    currentScreen = "login"
                                },
                                onRegisterSuccess = { _, _ ->
                                    currentScreen = "login"
                                }
                            )
                        }

                        "student" -> {
                            StudentDashboard(
                                userName = userName,
                                onQuizzesClick = {
                                    currentScreen = "availableQuizzes"
                                },
                                onResultsClick = {
                                    featureTitle =
                                        if (language == "ar")
                                            "نتائجي"
                                        else
                                            "My Results"
                                    showFeatureDialog = true
                                },
                                onProfileClick = {
                                    previousScreen = "student"
                                    currentScreen = "profile"
                                },
                                onLogout = {
                                    tokenManager.clearToken()
                                    userName = ""
                                    userEmail = ""
                                    userRole = "Student"
                                    currentScreen = "login"
                                }
                            )
                        }

                        "instructor" -> {
                            InstructorDashboard(
                                userName = userName,
                                onCreateQuizClick = {
                                    currentScreen = "manageQuizzes"
                                },
                                onManageQuizzesClick = {
                                    currentScreen = "manageQuizzes"
                                },
                                onResultsClick = {
                                    featureTitle =
                                        if (language == "ar")
                                            "نتائج الطلاب"
                                        else
                                            "Student Results"
                                    showFeatureDialog = true
                                },
                                onProfileClick = {
                                    previousScreen = "instructor"
                                    currentScreen = "profile"
                                },
                                onLogout = {
                                    tokenManager.clearToken()
                                    userName = ""
                                    userEmail = ""
                                    userRole = "Student"
                                    currentScreen = "login"
                                }
                            )
                        }
                        "availableQuizzes" -> {
                            StudentQuizFlow(
                                onBackClick = {
                                    currentScreen = "student"
                                }
                            )
                        }
                        "manageQuizzes" -> {
                            AppNavigation(
                                onBackClick = {
                                    currentScreen = "instructor"
                                }
                            )
                        }

                        "profile" -> {
                            ProfileScreen(
                                userName = userName,
                                userEmail = userEmail,

                                onBack = {
                                    currentScreen = previousScreen
                                },
                                onLogout = {
                                    tokenManager.clearToken()
                                    userName = ""
                                    userEmail = ""
                                    userRole = "Student"
                                    currentScreen = "login"
                                },
                                onAddressClick = {
                                    previousScreen = "profile"
                                    currentScreen = "addresses"
                                },
                                onSettingsClick = {
                                    previousScreen = "profile"
                                    currentScreen = "settings"
                                }
                            )
                        }

                        "addresses" -> {
                            AddressesScreen(
                                onBack = {
                                    currentScreen = previousScreen
                                }
                            )
                        }

                        "settings" -> {
                            SettingsScreen(
                                darkTheme = darkTheme,
                                onThemeChange = { enabled ->
                                    darkTheme = enabled

                                    appPreferences.edit()
                                        .putBoolean("dark_theme", enabled)
                                        .apply()
                                },
                                language = language,
                                onLanguageChange = { newLanguage ->
                                    changeLanguage(newLanguage)
                                },
                                onBack = {
                                    currentScreen = previousScreen
                                },
                                userName = userName,
                                userEmail = userEmail,
                                onSaveProfile = { name, email ->
                                    userName = name
                                    userEmail = email
                                }
                            )
                        }
                    }

                    if (showFeatureDialog) {
                        AlertDialog(
                            onDismissRequest = {
                                showFeatureDialog = false
                            },
                            title = {
                                Text(featureTitle)
                            },
                            text = {
                                Text(
                                    if (language == "ar") {
                                        "هذه الخاصية قيد التجهيز وسيتم ربطها قريباً."
                                    } else {
                                        "This feature is under development and will be connected soon."
                                    }
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showFeatureDialog = false
                                    }
                                ) {
                                    Text(
                                        if (language == "ar") "حسناً"
                                        else "OK"
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}