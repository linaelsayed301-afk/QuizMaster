package com.example.quizmaster.api

import com.google.gson.annotations.SerializedName

// Data sent to the server
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val gender: String? = null,
    val role: String = "Student"
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UpdateProfileRequest(
    val name: String,
    val email: String,
    val language: String? = null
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
    val email: String,
    val gender: String? = null,

    @SerializedName("profile_picture")
    val profilePicture: String? = null,

    val language: String? = "en",

    val role: String = "Student"
)

data class ProfilePictureResponse(
    val message: String,
    @SerializedName("profile_picture")
    val profilePicture: String?
)

data class ErrorResponse(
    val message: String?
)
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)