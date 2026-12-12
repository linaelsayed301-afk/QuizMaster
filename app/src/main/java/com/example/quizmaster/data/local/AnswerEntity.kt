package com.example.quizmaster.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attempt_answers")
data class AnswerEntity(
    @PrimaryKey
    val id: String,

    val attemptId: String,
    val questionId: String,
    val selectedOptionId: String?,

    val answeredAt: Long
)