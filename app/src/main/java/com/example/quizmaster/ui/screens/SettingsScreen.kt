package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.TokenManager
import com.example.quizmaster.api.UpdateProfileRequest
import com.example.quizmaster.api.ChangePasswordRequest
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit,
    userName: String,
    userEmail: String,
    onSaveProfile: (String, String) -> Unit
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()

    var selectedLanguage by remember(language) {
        mutableStateOf(language)
    }

    val isArabic = selectedLanguage == "ar"

    fun t(english: String, arabic: String): String {
        return if (isArabic) arabic else english
    }

    var name by remember(userName) { mutableStateOf(userName) }
    var email by remember(userEmail) { mutableStateOf(userEmail) }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }

    BackHandler(
        enabled = showEditProfile || showChangePassword
    ) {
        showEditProfile = false
        showChangePassword = false
        message = ""
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text(t("← Back", "رجوع →"))
            }

            Text(
                text = t("Settings", "الإعدادات"),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.width(45.dp))
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Preferences
        Text(
            text = t("Preferences", "التفضيلات"),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = t("Language", "اللغة"),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row {
                RadioButton(
                    selected = selectedLanguage == "en",
                    onClick = { selectedLanguage = "en" }
                )
                Text(
                    text = "English",
                    modifier = Modifier.padding(top = 12.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Row {
                RadioButton(
                    selected = selectedLanguage == "ar",
                    onClick = { selectedLanguage = "ar" }
                )
                Text(
                    text = "العربية",
                    modifier = Modifier.padding(top = 12.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    message = ""

                    val token = tokenManager.getToken()

                    if (token == null) {
                        message = t("Please login again", "من فضلك سجّل الدخول مرة أخرى")
                        isLoading = false
                        return@launch
                    }

                    try {
                        val response = ApiClient.apiService.updateProfile(
                            token = "Bearer $token",
                            request = UpdateProfileRequest(
                                name = name.trim(),
                                email = email.trim(),
                                language = selectedLanguage
                            )
                        )

                        if (response.isSuccessful) {
                            onLanguageChange(selectedLanguage)
                            message = t(
                                "Language saved successfully",
                                "تم حفظ اللغة بنجاح"
                            )
                        } else {
                            message = t(
                                "Could not save language",
                                "تعذر حفظ اللغة"
                            )
                        }
                    } catch (e: Exception) {
                        message = t("Connection error", "خطأ في الاتصال")
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(t("Save Language", "حفظ اللغة"))
        }

        Spacer(modifier = Modifier.height(20.dp))

        HorizontalDivider()

        // Appearance
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = t("Appearance", "المظهر"),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (darkTheme)
                    t("Dark Mode", "الوضع الداكن")
                else
                    t("Light Mode", "الوضع الفاتح"),
                color = MaterialTheme.colorScheme.onBackground
            )

            Switch(
                checked = darkTheme,
                onCheckedChange = onThemeChange
            )
        }

        HorizontalDivider()

        // Account Settings
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = t("Account Settings", "إعدادات الحساب"),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                showEditProfile = !showEditProfile
                showChangePassword = false
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(t("Edit Profile", "تعديل الملف الشخصي"))
        }

        if (showEditProfile) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("Full Name", "الاسم بالكامل")) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Button(
                onClick = {
                    if (name.isBlank() || !email.contains("@")) {
                        message = t(
                            "Please enter a valid name and email",
                            "من فضلك أدخل اسمًا وبريدًا إلكترونيًا صحيحًا"
                        )
                        return@Button
                    }

                    scope.launch {
                        isLoading = true
                        message = ""

                        val token = tokenManager.getToken()

                        if (token == null) {
                            message = t(
                                "Please login again",
                                "من فضلك سجّل الدخول مرة أخرى"
                            )
                            isLoading = false
                            return@launch
                        }

                        try {
                            val response = ApiClient.apiService.updateProfile(
                                token = "Bearer $token",
                                request = UpdateProfileRequest(
                                    name = name.trim(),
                                    email = email.trim()
                                )
                            )

                            if (response.isSuccessful) {
                                onSaveProfile(name.trim(), email.trim())
                                message = t(
                                    "Profile updated successfully",
                                    "تم تحديث الملف الشخصي بنجاح"
                                )
                                showEditProfile = false
                            } else {
                                message = t(
                                    "Update failed. Email may already be used.",
                                    "فشل التحديث. قد يكون البريد الإلكتروني مستخدمًا بالفعل."
                                )
                            }
                        } catch (e: Exception) {
                            message = t("Connection error", "خطأ في الاتصال")
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(t("Save Profile", "حفظ الملف الشخصي"))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                showChangePassword = !showChangePassword
                showEditProfile = false
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(t("Change Password", "تغيير كلمة المرور"))
        }

        if (showChangePassword) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = { Text(t("Current Password", "كلمة المرور الحالية")) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text(t("New Password", "كلمة المرور الجديدة")) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text(t("Confirm New Password", "تأكيد كلمة المرور الجديدة")) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    when {
                        currentPassword.isBlank() ||
                                newPassword.isBlank() ||
                                confirmPassword.isBlank() -> {
                            message = t(
                                "Please fill in all password fields",
                                "من فضلك املأ جميع حقول كلمة المرور"
                            )
                        }

                        newPassword.length < 8 -> {
                            message = t(
                                "New password must be at least 8 characters",
                                "كلمة المرور الجديدة يجب ألا تقل عن 8 أحرف"
                            )
                        }

                        newPassword != confirmPassword -> {
                            message = t(
                                "Passwords do not match",
                                "كلمتا المرور غير متطابقتين"
                            )
                        }

                        else -> {
                            scope.launch {
                                isLoading = true
                                message = ""

                                val token = tokenManager.getToken()

                                if (token == null) {
                                    message = t(
                                        "Please login again",
                                        "من فضلك سجّل الدخول مرة أخرى"
                                    )
                                    isLoading = false
                                    return@launch
                                }

                                try {
                                    val response = ApiClient.apiService.changePassword(
                                        token = "Bearer $token",
                                        request = ChangePasswordRequest(
                                            currentPassword = currentPassword,
                                            newPassword = newPassword
                                        )
                                    )

                                    if (response.isSuccessful) {
                                        message = t(
                                            "Password changed successfully",
                                            "تم تغيير كلمة المرور بنجاح"
                                        )
                                        currentPassword = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                        showChangePassword = false
                                    } else {
                                        message = t(
                                            "Could not change password. Check your current password.",
                                            "تعذر تغيير كلمة المرور. تأكد من كلمة المرور الحالية."
                                        )
                                    }
                                } catch (e: Exception) {
                                    message = t("Connection error", "خطأ في الاتصال")
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(t("Update Password", "تحديث كلمة المرور"))
            }
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator()
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = if (message.contains("successfully", ignoreCase = true) ||
                    message.contains("بنجاح")
                ) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }

        Spacer(modifier = Modifier.height(25.dp))
    }
}