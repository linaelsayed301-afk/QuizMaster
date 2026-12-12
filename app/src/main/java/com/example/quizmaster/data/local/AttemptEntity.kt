package com.example.quizmaster.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey
    val attemptId: String,

    val quizId: String,
    val studentId: String,

    val startedAt: Long,
    val remainingTimeSeconds: Int,

    val isSubmitted: Boolean = false
)