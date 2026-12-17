package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.TakenManager
import com.example.quizmaster.api.UpdateProfileRequest
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    userName: String = "",
    userEmail: String = "",
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onAddressClick: () -> Unit,
    onGradingResultsClick: () -> Unit
) {
    var name by remember(userName) { mutableStateOf(userName) }
    var email by remember(userEmail) { mutableStateOf(userEmail) }
    var isEditing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val tokenManager = remember { TakenManager(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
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
                        onSaveProfile(serverName, serverEmail)
                    }
                } else {
                    message = "Could not load profile"
                }
            } catch (e: Exception) {
                message = "Connection error while loading profile"
            }
        } else {
            message = "Please login again"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "My Profile",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(text = "👤", fontSize = 75.sp)

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (darkTheme) "Dark Mode" else "Light Mode",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium
            )

            Switch(
                checked = darkTheme,
                onCheckedChange = onThemeChange
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        if (isEditing) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (name.isNotBlank() && email.contains("@")) {
                        scope.launch {
                            isLoading = true
                            message = ""

                            val token = tokenManager.getToken()

                            if (token == null) {
                                message = "Please login again"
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
                                    isEditing = false
                                    message = "Profile updated successfully!"
                                } else {
                                    message = "Update failed. Email may already be used."
                                }
                            } catch (e: Exception) {
                                message = "Connection error. Please try again."
                            } finally {
                                isLoading = false
                            }
                        }
                    } else {
                        message = "Please enter a valid name and email"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text("Save Changes")
                }
            }

            TextButton(
                onClick = {
                    name = userName
                    email = userEmail
                    message = ""
                    isEditing = false
                },
                enabled = !isLoading
            ) {
                Text("Cancel")
            }

        } else {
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

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    message = ""
                    isEditing = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Profile")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddressClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("My saved Addresses")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGradingResultsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test Grading Results")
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
                Text("Logout")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            color = if (message == "Profile updated successfully!")
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.error
        )
    }
}