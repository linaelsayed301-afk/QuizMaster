package com.example.myapplication

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface AnalyticsApi {

    @GET("quizzes/{id}/analytics")
    fun getQuizAnalytics(
        @Path("id") quizId: Int
    ): Call<JsonObject>
}