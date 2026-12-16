package com.example.quizmaster.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.api.AddressRequest
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.TokenManager
import kotlinx.coroutines.launch

data class SavedAddress(
    val id: Int,
    val title: String,
    val address: String,
    val isDefault: Boolean = false
)

@Composable
fun AddressesScreen(onBack: () -> Unit) {
    var addresses by remember { mutableStateOf(listOf<SavedAddress>()) }
    var showDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableIntStateOf(-1) }
    var addressTitle by remember { mutableStateOf("") }
    var addressDetails by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()

    // Read selected language
    val preferences = remember {
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    }

    val language = preferences.getString("language", "en") ?: "en"
    val isArabic = language == "ar"

    fun t(english: String, arabic: String): String {
        return if (isArabic) arabic else english
    }

    suspend fun loadAddresses() {
        val token = tokenManager.getToken()

        if (token == null) {
            message = t("Please login again", "من فضلك سجّل الدخول مرة أخرى")
            return
        }

        try {
            isLoading = true
            val response = ApiClient.apiService.getAddresses("Bearer $token")

            if (response.isSuccessful) {
                val array = response.body()
                    ?.asJsonObject
                    ?.getAsJsonArray("addresses")

                addresses = array?.map { item ->
                    val obj = item.asJsonObject
                    SavedAddress(
                        id = obj.get("id").asInt,
                        title = obj.get("title").asString,
                        address = obj.get("address_line").asString,
                        isDefault = obj.get("is_default").asInt == 1
                    )
                } ?: emptyList()

                message = ""
            } else {
                message = t(
                    "Could not load addresses",
                    "تعذر تحميل العناوين"
                )
            }
        } catch (e: Exception) {
            message = t(
                "Connection error while loading addresses",
                "حدث خطأ في الاتصال أثناء تحميل العناوين"
            )
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadAddresses()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text(t("Back", "رجوع"))
            }

            Text(
                text = t("Saved Addresses", "العناوين المحفوظة"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                editingId = -1
                addressTitle = ""
                addressDetails = ""
                showDialog = true
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(t("+ Add New Address", "+ إضافة عنوان جديد"))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!isLoading && addresses.isEmpty()) {
            Text(
                text = t(
                    "No saved addresses yet.",
                    "لا توجد عناوين محفوظة حتى الآن."
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { address ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = address.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = address.address,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (address.isDefault) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = t("Default Address", "العنوان الافتراضي"),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        editingId = address.id
                                        addressTitle = address.title
                                        addressDetails = address.address
                                        message = ""
                                        showDialog = true
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text(t("Edit", "تعديل"))
                                }

                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val token = tokenManager.getToken()
                                            if (token != null) {
                                                try {
                                                    isLoading = true
                                                    val response =
                                                        ApiClient.apiService.deleteAddress(
                                                            "Bearer $token",
                                                            address.id
                                                        )

                                                    if (response.isSuccessful) {
                                                        message = t(
                                                            "Address deleted",
                                                            "تم حذف العنوان"
                                                        )
                                                        loadAddresses()
                                                    } else {
                                                        message = t(
                                                            "Could not delete address",
                                                            "تعذر حذف العنوان"
                                                        )
                                                    }
                                                } catch (e: Exception) {
                                                    message = t(
                                                        "Connection error",
                                                        "حدث خطأ في الاتصال"
                                                    )
                                                } finally {
                                                    isLoading = false
                                                }
                                            } else {
                                                message = t(
                                                    "Please login again",
                                                    "من فضلك سجّل الدخول مرة أخرى"
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text(t("Delete", "حذف"))
                                }

                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val token = tokenManager.getToken()
                                            if (token != null) {
                                                try {
                                                    isLoading = true
                                                    val response =
                                                        ApiClient.apiService.updateAddress(
                                                            "Bearer $token",
                                                            address.id,
                                                            AddressRequest(
                                                                title = address.title,
                                                                addressLine = address.address,
                                                                isDefault = true
                                                            )
                                                        )

                                                    if (response.isSuccessful) {
                                                        message = t(
                                                            "Default address updated",
                                                            "تم تحديث العنوان الافتراضي"
                                                        )
                                                        loadAddresses()
                                                    } else {
                                                        message = t(
                                                            "Could not update default address",
                                                            "تعذر تحديث العنوان الافتراضي"
                                                        )
                                                    }
                                                } catch (e: Exception) {
                                                    message = t(
                                                        "Connection error",
                                                        "حدث خطأ في الاتصال"
                                                    )
                                                } finally {
                                                    isLoading = false
                                                }
                                            } else {
                                                message = t(
                                                    "Please login again",
                                                    "من فضلك سجّل الدخول مرة أخرى"
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isLoading && !address.isDefault
                                ) {
                                    Text(t("Set Default", "تعيين كافتراضي"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    if (editingId == -1)
                        t("Add Address", "إضافة عنوان")
                    else
                        t("Edit Address", "تعديل العنوان")
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = addressTitle,
                        onValueChange = { addressTitle = it },
                        label = {
                            Text(t("Address Title", "اسم العنوان"))
                        },
                        enabled = !isLoading
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = addressDetails,
                        onValueChange = { addressDetails = it },
                        label = {
                            Text(t("Full Address", "العنوان بالتفصيل"))
                        },
                        enabled = !isLoading
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        if (
                            addressTitle.isNotBlank() &&
                            addressDetails.isNotBlank()
                        ) {
                            scope.launch {
                                val token = tokenManager.getToken()

                                if (token == null) {
                                    message = t(
                                        "Please login again",
                                        "من فضلك سجّل الدخول مرة أخرى"
                                    )
                                    return@launch
                                }

                                try {
                                    isLoading = true

                                    val request = AddressRequest(
                                        title = addressTitle.trim(),
                                        addressLine = addressDetails.trim(),
                                        isDefault = if (editingId == -1) {
                                            addresses.isEmpty()
                                        } else {
                                            addresses.find {
                                                it.id == editingId
                                            }?.isDefault ?: false
                                        }
                                    )

                                    val response = if (editingId == -1) {
                                        ApiClient.apiService.addAddress(
                                            "Bearer $token",
                                            request
                                        )
                                    } else {
                                        ApiClient.apiService.updateAddress(
                                            "Bearer $token",
                                            editingId,
                                            request
                                        )
                                    }

                                    if (response.isSuccessful) {
                                        showDialog = false
                                        message = t(
                                            "Address saved successfully",
                                            "تم حفظ العنوان بنجاح"
                                        )
                                        loadAddresses()
                                    } else {
                                        message = t(
                                            "Could not save address",
                                            "تعذر حفظ العنوان"
                                        )
                                    }
                                } catch (e: Exception) {
                                    message = t(
                                        "Connection error",
                                        "حدث خطأ في الاتصال"
                                    )
                                } finally {
                                    isLoading = false
                                }
                            }
                        } else {
                            message = t(
                                "Please fill in both fields",
                                "من فضلك املأ الحقلين"
                            )
                        }
                    }
                ) {
                    Text(t("Save", "حفظ"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false },
                    enabled = !isLoading
                ) {
                    Text(t("Cancel", "إلغاء"))
                }
            }
        )
    }
}