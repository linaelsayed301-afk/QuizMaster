package com.example.quizmaster.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(
    userName: String = "",
    userEmail: String = "",
    onLogout: () -> Unit,
    onAddressClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember(userName) { mutableStateOf(userName) }
    var email by remember(userEmail) { mutableStateOf(userEmail) }
    var message by remember { mutableStateOf("") }

    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }

    val appPreferences = remember {
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    }

    val language = appPreferences.getString("language", "en") ?: "en"
    val isArabic = language == "ar"

    fun t(english: String, arabic: String): String {
        return if (isArabic) arabic else english
    }

    val preferences = remember {
        context.getSharedPreferences("profile_settings", Context.MODE_PRIVATE)
    }

    val profileImageKey = "profile_image_${userEmail.trim().lowercase()}"

    var imageUri by remember(userEmail) {
        mutableStateOf(
            preferences.getString(profileImageKey, null)?.let {
                Uri.parse(it)
            }
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            imageUri = uri

            preferences.edit()
                .putString(profileImageKey, uri.toString())
                .apply()
        }
    }

    val profileBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = imageUri
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                imageUri?.let { uri ->
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    LaunchedEffect(userEmail) {
        val token = tokenManager.getToken()

        if (token != null) {
            try {
                val response = ApiClient.apiService.getProfile("Bearer $token")

                if (response.isSuccessful) {
                    val user = response.body()
                        ?.asJsonObject
                        ?.getAsJsonObject("user")

                    val serverName = user?.get("name")?.asString
                    val serverEmail = user?.get("email")?.asString

                    if (serverName != null && serverEmail != null) {
                        name = serverName
                        email = serverEmail
                    }
                } else {
                    message = t(
                        "Could not load profile",
                        "تعذر تحميل الملف الشخصي"
                    )
                }
            } catch (e: Exception) {
                message = t(
                    "Connection error while loading profile",
                    "حدث خطأ في الاتصال أثناء تحميل الملف الشخصي"
                )
            }
        } else {
            message = t(
                "Please login again",
                "من فضلك سجّلي الدخول مرة أخرى"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Text(
                        text = if (isArabic) "→" else "←",
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = t("My Profile", "ملفي الشخصي"),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(onClick = onSettingsClick) {
                Text(text = "🌐", fontSize = 25.sp)
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable {
                    imagePicker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (profileBitmap != null) {
                Image(
                    bitmap = profileBitmap!!.asImageBitmap(),
                    contentDescription = t("Profile Picture", "الصورة الشخصية"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(text = "👤", fontSize = 65.sp)
            }
        }

        TextButton(
            onClick = {
                imagePicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
        ) {
            Text(t("Change Profile Picture", "تغيير الصورة الشخصية"))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = name,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = email,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = onAddressClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(t("My Saved Addresses", "عناويني المحفوظة"))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text(t("Logout", "تسجيل الخروج"))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}