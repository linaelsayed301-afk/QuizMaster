package com.example.quizmaster.model

import com.google.gson.annotations.SerializedName

data class Option(
    @SerializedName("option_id")
    val id: Int,

    @SerializedName("question_id")
    val questionId: Int,

    @SerializedName("option_text")
    val optionText: String,

    @SerializedName("is_correct")
    val isCorrect: Int
)