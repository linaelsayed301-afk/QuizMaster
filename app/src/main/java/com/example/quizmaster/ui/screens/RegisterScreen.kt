package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.LocalAppLanguage
import com.example.quizmaster.LocalChangeAppLanguage
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.RegisterRequest
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    onRegisterSuccess: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var gender by remember { mutableStateOf("Female") }
    var role by remember { mutableStateOf("Student") }

    var message by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val language = LocalAppLanguage.current
    val changeLanguage = LocalChangeAppLanguage.current
    val isArabic = language == "ar"

    val colors = MaterialTheme.colorScheme

    fun t(english: String, arabic: String): String {
        return if (isArabic) arabic else english
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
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

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = t("Create Account", "إنشاء حساب"),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(t("Full Name", "الاسم بالكامل")) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(t("Email", "البريد الإلكتروني")) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = t("Account Type", "نوع الحساب"),
            modifier = Modifier.fillMaxWidth(),
            color = colors.onBackground,
            fontWeight = FontWeight.Medium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = role == "Student",
                    onClick = { role = "Student" },
                    enabled = !isLoading
                )
                Text(t("Student", "طالب"), color = colors.onBackground)
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = role == "Instructor",
                    onClick = { role = "Instructor" },
                    enabled = !isLoading
                )
                Text(t("Instructor", "مُدرّس"), color = colors.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = t("Gender", "النوع"),
            modifier = Modifier.fillMaxWidth(),
            color = colors.onBackground,
            fontWeight = FontWeight.Medium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = gender == "Female",
                    onClick = { gender = "Female" },
                    enabled = !isLoading
                )
                Text(t("Female", "أنثى"), color = colors.onBackground)
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = gender == "Male",
                    onClick = { gender = "Male" },
                    enabled = !isLoading
                )
                Text(t("Male", "ذكر"), color = colors.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(t("Password", "كلمة المرور")) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(t("Confirm Password", "تأكيد كلمة المرور")) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = if (isSuccess) colors.primary else colors.error
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                isSuccess = false

                message = when {
                    name.isBlank() ->
                        t(
                            "Please enter your name",
                            "من فضلك أدخلي اسمك"
                        )

                    email.isBlank() || !email.contains("@") ->
                        t(
                            "Please enter a valid email",
                            "من فضلك أدخلي بريدًا إلكترونيًا صحيحًا"
                        )

                    password.length < 8 ->
                        t(
                            "Password must be at least 8 characters",
                            "يجب أن تتكون كلمة المرور من 8 أحرف على الأقل"
                        )

                    password != confirmPassword ->
                        t(
                            "Passwords do not match",
                            "كلمتا المرور غير متطابقتين"
                        )

                    else -> ""
                }

                if (message.isEmpty()) {
                    scope.launch {
                        isLoading = true

                        try {
                            val response = ApiClient.apiService.register(
                                RegisterRequest(
                                    name = name.trim(),
                                    email = email.trim(),
                                    password = password,
                                    gender = gender,
                                    role = role
                                )
                            )

                            if (response.isSuccessful) {
                                isSuccess = true
                                message = t(
                                    "Account created successfully!",
                                    "تم إنشاء الحساب بنجاح!"
                                )
                                onRegisterSuccess(
                                    name.trim(),
                                    email.trim()
                                )
                            } else {
                                message = t(
                                    "Registration failed. Email may already be registered.",
                                    "فشل إنشاء الحساب. قد يكون البريد الإلكتروني مسجلًا بالفعل."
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
                Text(t("Create Account", "إنشاء حساب"))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBackToLogin,
            enabled = !isLoading
        ) {
            Text(
                t(
                    "Already have an account? Login",
                    "لديك حساب بالفعل؟ تسجيل الدخول"
                ),
                color = colors.primary
            )
        }
    }
}