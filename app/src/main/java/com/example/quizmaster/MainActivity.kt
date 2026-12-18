package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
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
import com.example.quizmaster.ui.screens.MyResultsScreen
import com.example.quizmaster.ui.analytics.AnalyticsDashboard
import com.example.quizmaster.ui.theme.QuizMasterTheme
import com.example.quizmaster.navigation.AppNavigation
import com.example.quizmaster.ui.quizStudent.StudentQuizFlow
import androidx.compose.runtime.mutableStateOf
import com.example.quizmaster.api.ApiClient
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
                mutableStateOf(appPreferences.getBoolean("dark_theme", false))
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

                    var showSplash by remember { mutableStateOf(true) }
                    var currentScreen by remember { mutableStateOf("login") }

                    var userName by remember { mutableStateOf("") }
                    var userEmail by remember { mutableStateOf("") }
                    var userId by remember { mutableStateOf(0) }
                    var userRole by remember { mutableStateOf("Student") }
                    var unreadCount by remember { mutableIntStateOf(0) }
                    var showNotificationsDialog by remember { mutableStateOf(false) }

                    val notifications = remember {
                        mutableStateListOf<Triple<Int, String, Boolean>>()
                    }

                    val scope = rememberCoroutineScope()

                    var previousScreen by remember {
                        mutableStateOf("student")
                    }

                    var showFeatureDialog by remember {
                        mutableStateOf(false)
                    }

                    var featureTitle by remember {
                        mutableStateOf("")
                    }

                    BackHandler(enabled = currentScreen != "login") {
                        when (currentScreen) {
                            "register" -> currentScreen = "login"
                            "student", "instructor" -> currentScreen = "login"
                            "availableQuizzes" -> currentScreen = "student"
                            "manageQuizzes" -> currentScreen = "instructor"
                            "analytics" -> currentScreen = "instructor"
                            "myResults" -> currentScreen = "student"
                            "profile" -> {
                                currentScreen = previousScreen
                            }

                            "addresses" -> {
                                currentScreen = "profile"
                            }

                            "settings" -> {
                                currentScreen = "profile"
                            }
                            else -> currentScreen = "login"
                        }
                    }

                    LaunchedEffect(Unit) {
                        delay(1000)
                        showSplash = false
                    }
                    LaunchedEffect(currentScreen, userId) {
                        if (currentScreen == "student" && userId > 0) {
                            try {
                                val response = ApiClient.apiService.getNotifications(userId)

                                if (response.isSuccessful) {
                                    val body = response.body()?.asJsonObject

                                    unreadCount = body
                                        ?.get("unread_count")
                                        ?.asInt ?: 0

                                    notifications.clear()

                                    val items = body
                                        ?.getAsJsonArray("notifications")

                                    items?.forEach { element ->
                                        val item = element.asJsonObject

                                        val id = item.get("notification_id").asInt
                                        val title = item.get("title").asString
                                        val readValue = item.get("is_read")?.toString()

                                        val isRead =
                                            readValue == "true" ||
                                                    readValue == "1" ||
                                                    readValue == "\"1\""

                                        notifications.add(
                                            Triple(id, title, isRead)
                                        )
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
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
                                        userId= user.id

                                        user.language?.let { savedLanguage ->
                                            if (savedLanguage == "ar" || savedLanguage == "en") {
                                                changeLanguage(savedLanguage)
                                            }
                                        }

                                        userRole =
                                            if (
                                                user.role.equals("Instructor", true) ||
                                                user.role.equals("Teacher", true)
                                            ) "Instructor" else "Student"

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
                                unreadCount = unreadCount,
                                onNotificationsClick = {
                                    showNotificationsDialog = true
                                },
                                onQuizzesClick = {
                                    currentScreen = "availableQuizzes"
                                },
                                onResultsClick = {
                                    currentScreen = "myResults"
                                },
                                onProfileClick = {
                                    previousScreen = "student"
                                    currentScreen = "profile"
                                },
                                onLogout = {
                                    tokenManager.clearToken()
                                    userName = ""
                                    userEmail = ""
                                    userId = 0
                                    unreadCount = 0
                                    notifications.clear()
                                    userRole = "Student"
                                    currentScreen = "login"
                                }
                            )
                        }

                        "myResults" -> {
                            MyResultsScreen(
                                token = tokenManager.getToken().orEmpty(),
                                onDashboard = {
                                    currentScreen = "student"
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
                                        if (language == "ar") "نتائج الطلاب"
                                        else "Student Results"
                                    showFeatureDialog = true
                                },
                                onAnalyticsClick = {
                                    currentScreen = "analytics"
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

                        "analytics" -> {
                            AnalyticsDashboard()
                        }

                        "availableQuizzes" -> {
                            StudentQuizFlow(
                                userId = userId,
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
                    if (showNotificationsDialog) {
                        AlertDialog(
                            onDismissRequest = {
                                showNotificationsDialog = false
                            },
                            title = {
                                Text(
                                    if (language == "ar") "الإشعارات"
                                    else "Notifications"
                                )
                            },
                            text = {
                                Column {
                                    if (notifications.isEmpty()) {
                                        Text(
                                            if (language == "ar")
                                                "لا توجد إشعارات حالياً"
                                            else
                                                "No notifications yet"
                                        )
                                    } else {
                                        notifications.forEach { notification ->
                                            TextButton(
                                                onClick = {
                                                    scope.launch {
                                                        try {
                                                            val response =
                                                                ApiClient.apiService.markNotificationRead(
                                                                    notification.first
                                                                )

                                                            if (response.isSuccessful) {
                                                                if (!notification.third) {
                                                                    unreadCount =
                                                                        (unreadCount - 1).coerceAtLeast(0)
                                                                }

                                                                val index = notifications.indexOf(notification)

                                                                if (index >= 0) {
                                                                    notifications[index] =
                                                                        Triple(
                                                                            notification.first,
                                                                            notification.second,
                                                                            true
                                                                        )
                                                                }
                                                            }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                }
                                            ) {
                                                Text(
                                                    text = (if (!notification.third) "🔴 " else "") +
                                                            notification.second
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showNotificationsDialog = false
                                    }
                                ) {
                                    Text(if (language == "ar") "إغلاق" else "Close")
                                }
                            }
                        )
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
                                    Text(if (language == "ar") "حسناً" else "OK")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}