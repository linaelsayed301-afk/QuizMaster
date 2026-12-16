package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.LocalAppLanguage
import com.example.quizmaster.LocalChangeAppLanguage
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.LoginRequest
import com.example.quizmaster.api.TokenManager
import com.example.quizmaster.api.UserData
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    onLoginSuccess: (UserData) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val language = LocalAppLanguage.current
    val changeLanguage = LocalChangeAppLanguage.current
    val isArabic = language == "ar"

    val colors = MaterialTheme.colorScheme

    fun t(english: String, arabic: String): String {
        return if (isArabic) arabic else english
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    changeLanguage(if (isArabic) "en" else "ar")
                }
            ) {
                Text(
                    text = if (isArabic) "🌐 English" else "🌐 العربية",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = t("Welcome Back!", "مرحبًا بعودتك!"),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = t(
                "Login to your QuizMaster account",
                "سجّلي الدخول إلى حسابك في QuizMaster"
            ),
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(t("Email", "البريد الإلكتروني")) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface
            )
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(t("Password", "كلمة المرور")) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                message = when {
                    email.isBlank() ->
                        t(
                            "Please enter your email",
                            "من فضلك أدخلي البريد الإلكتروني"
                        )

                    !email.contains("@") ->
                        t(
                            "Please enter a valid email",
                            "من فضلك أدخلي بريدًا إلكترونيًا صحيحًا"
                        )

                    password.isBlank() ->
                        t(
                            "Please enter your password",
                            "من فضلك أدخلي كلمة المرور"
                        )

                    else -> ""
                }

                if (message.isEmpty()) {
                    scope.launch {
                        isLoading = true

                        try {
                            val response = ApiClient.apiService.login(
                                LoginRequest(
                                    email = email.trim(),
                                    password = password
                                )
                            )

                            if (response.isSuccessful) {
                                val result = response.body()

                                if (result?.token != null &&
                                    result.user != null
                                ) {
                                    TokenManager(context).saveToken(result.token)
                                    onLoginSuccess(result.user)
                                } else {
                                    message = t(
                                        "Invalid server response",
                                        "استجابة غير صحيحة من الخادم"
                                    )
                                }
                            } else {
                                message = t(
                                    "Login failed. Check your email and password.",
                                    "فشل تسجيل الدخول. تأكدي من البريد الإلكتروني وكلمة المرور."
                                )
                            }
                        } catch (e: Exception) {
                            message = t(
                                "Connection error. Please try again.",
                                "حدث خطأ في الاتصال. حاولي مرة أخرى."
                            )
                        } finally {
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = colors.onPrimary
                )
            } else {
                Text(t("Login", "تسجيل الدخول"))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = onRegisterClick,
            enabled = !isLoading
        ) {
            Text(
                t(
                    "Don't have an account? Register",
                    "ليس لديك حساب؟ إنشاء حساب"
                ),
                color = colors.primary
            )
        }
    }
}