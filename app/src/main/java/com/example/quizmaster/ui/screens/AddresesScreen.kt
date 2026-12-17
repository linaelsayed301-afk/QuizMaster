package com.example.quizmaster.ui.screens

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
import com.example.quizmaster.api.TakenManager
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
    val tokenManager = remember { TakenManager(context) }
    val scope = rememberCoroutineScope()

    suspend fun loadAddresses() {
        val token = tokenManager.getToken()

        if (token == null) {
            message = "Please login again"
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
                message = "Could not load addresses"
            }
        } catch (e: Exception) {
            message = "Connection error while loading addresses"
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
                Text("Back")
            }

            Text(
                text = "Saved Addresses",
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
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("+ Add New Address")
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
                text = "No saved addresses yet.",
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
                                    text = "Default Address",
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
                                        showDialog = true
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text("Edit")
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
                                                        message = "Address deleted"
                                                        loadAddresses()
                                                    } else {
                                                        message = "Could not delete address"
                                                    }
                                                } catch (e: Exception) {
                                                    message = "Connection error"
                                                } finally {
                                                    isLoading = false
                                                }
                                            } else {
                                                message = "Please login again"
                                            }
                                        }
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text("Delete")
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
                                                        message = "Default address updated"
                                                        loadAddresses()
                                                    } else {
                                                        message = "Could not update default address"
                                                    }
                                                } catch (e: Exception) {
                                                    message = "Connection error"
                                                } finally {
                                                    isLoading = false
                                                }
                                            } else {
                                                message = "Please login again"
                                            }
                                        }
                                    },
                                    enabled = !isLoading && !address.isDefault
                                ) {
                                    Text("Set Default")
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
                Text(if (editingId == -1) "Add Address" else "Edit Address")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = addressTitle,
                        onValueChange = { addressTitle = it },
                        label = { Text("Address Title") }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = addressDetails,
                        onValueChange = { addressDetails = it },
                        label = { Text("Full Address") }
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
                                    message = "Please login again"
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
                                        message = "Address saved successfully"
                                        loadAddresses()
                                    } else {
                                        message = "Could not save address"
                                    }
                                } catch (e: Exception) {
                                    message = "Connection error"
                                } finally {
                                    isLoading = false
                                }
                            }
                        } else {
                            message = "Please fill in both fields"
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}