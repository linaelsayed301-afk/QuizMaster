package com.example.quizmaster.model

import com.google.gson.annotations.SerializedName

data class Question(
    @SerializedName("question_id")
    val id: Int,

    @SerializedName("quiz_id")
    val quizId: Int,

    @SerializedName("question_text")
    val questionText: String,

    val options: List<Option>,

    val correctAnswer: Int = options.indexOfFirst { it.isCorrect == 1 }
)