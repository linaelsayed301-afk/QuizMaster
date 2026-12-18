package com.example.quizmaster.api

import com.google.gson.JsonElement
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<JsonElement>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("users/me")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): Response<JsonElement>

    @PUT("users/me")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): Response<JsonElement>

    // Upload profile picture
    @Multipart
    @POST("users/me/profile-picture")
    suspend fun uploadProfilePicture(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part
    ): Response<ProfilePictureResponse>

    @GET("addresses")
    suspend fun getAddresses(
        @Header("Authorization") token: String
    ): Response<JsonElement>

    @POST("addresses")
    suspend fun addAddress(
        @Header("Authorization") token: String,
        @Body request: AddressRequest
    ): Response<JsonElement>

    @PUT("addresses/{id}")
    suspend fun updateAddress(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: AddressRequest
    ): Response<JsonElement>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<JsonElement>

    // Change password
    @PUT("users/me/password")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Body request: ChangePasswordRequest
    ): Response<JsonElement>
    // Grading & Results




    // Submit Quiz Attempt
    @POST("api/quizzes/{quizId}/attempts")
    suspend fun submitAttempt(
        @Path("quizId") quizId: Int,
        @Body request: SubmitAttemptRequest
    ): Response<SubmitAttemptResponse>

    // Member 5 - Analytics

    @GET("analytics/summary")
    suspend fun getAnalyticsSummary(): Response<JsonElement>

    @GET("analytics/students")
    suspend fun getAnalyticsStudents(): Response<JsonElement>

    @GET("analytics/quizzes")
    suspend fun getAnalyticsQuizzes(): Response<JsonElement>

    @GET("analytics/questions")
    suspend fun getAnalyticsQuestions(): Response<JsonElement>

    // Student My Results

    @GET("api/results/me")
    suspend fun getMyResults(
        @Header("Authorization") token: String
    ): Response<JsonElement>

    // Student Notifications

    @GET("api/users/{userId}/notifications")
    suspend fun getNotifications(
        @Path("userId") userId: Int
    ): Response<JsonElement>

    @PUT("api/notifications/{id}/read")
    suspend fun markNotificationRead(
        @Path("id") notificationId: Int
    ): Response<JsonElement>
}
