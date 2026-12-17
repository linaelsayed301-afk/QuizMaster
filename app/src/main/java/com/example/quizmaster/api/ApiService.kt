package com.example.quizmaster.api

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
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

    // Grading & Results

    @POST("api/attempts/start")
    suspend fun startAttempt(
        @Body request: StartAttemptRequest
    ): Response<StartAttemptResponse>

    @POST("api/attempt-answers/save")
    suspend fun saveAnswer(
        @Body request: SaveAnswerRequest
    ): Response<SaveAnswerResponse>

    @POST("api/results/calculate/{attempt_id}")
    suspend fun calculateResult(
        @Path("attempt_id") attemptId: Int
    ): Response<CalculateResultResponse>
}