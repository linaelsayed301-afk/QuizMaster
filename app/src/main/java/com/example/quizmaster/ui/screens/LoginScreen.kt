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
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.LoginRequest
import com.example.quizmaster.api.TokenManager
import com.example.quizmaster.api.UserData
import com.example.quizmaster.ui.theme.*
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBlue)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back!",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = DarkNavy
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Login to your QuizMaster account",
            color = DeepBlue
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                message = when {
                    email.isBlank() -> "Please enter your email"
                    !email.contains("@") -> "Please enter a valid email"
                    password.isBlank() -> "Please enter your password"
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

                                if (result?.token != null && result.user != null) {
                                    TokenManager(context).saveToken(result.token)
                                    onLoginSuccess(result.user)
                                } else {
                                    message = "Invalid server response"
                                }
                            } else {
                                message = "Login failed. Check your email and password."
                            }
                        } catch (e: Exception) {
                            message = "Connection error. Please try again."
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
                containerColor = BabyBlue,
                contentColor = DarkNavy
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = DarkNavy
                )
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = onRegisterClick,
            enabled = !isLoading
        ) {
            Text("Don't have an account? Register")
        }
    }
}