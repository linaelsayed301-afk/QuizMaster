package com.example.quizmaster.model

import com.google.gson.annotations.SerializedName

data class Quiz(
    @SerializedName("quiz_id")
    val id: Int,

    val title: String,

    val description: String?,

    val duration: Int,

    @SerializedName("total_questions")
    val totalQuestions: Int
)