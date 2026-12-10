package com.example.quizmaster.api

import com.google.gson.annotations.SerializedName

// Data sent to the server
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UpdateProfileRequest(
    val name: String,
    val email: String
)

data class AddressRequest(
    val title: String,
    @SerializedName("address_line")
    val addressLine: String,
    @SerializedName("is_default")
    val isDefault: Boolean
)

// Data received from the server
data class LoginResponse(
    val message: String,
    val token: String?,
    val user: UserData?
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String
)

data class ErrorResponse(
    val message: String?
)