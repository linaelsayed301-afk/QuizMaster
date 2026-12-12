package com.example.quizmaster.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AttemptDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAttempt(attempt: AttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAnswer(answer: AnswerEntity)

    @Query("SELECT * FROM attempts WHERE attemptId = :attemptId")
    suspend fun getAttempt(attemptId: String): AttemptEntity?

    @Query("SELECT * FROM attempt_answers WHERE attemptId = :attemptId")
    suspend fun getAnswers(attemptId: String): List<AnswerEntity>

    @Query("DELETE FROM attempt_answers WHERE attemptId = :attemptId")
    suspend fun deleteAnswers(attemptId: String)

    @Query("UPDATE attempts SET remainingTimeSeconds = :seconds WHERE attemptId = :attemptId")
    suspend fun updateRemainingTime(attemptId: String, seconds: Int)

    @Query("UPDATE attempts SET isSubmitted = 1 WHERE attemptId = :attemptId")
    suspend fun markAsSubmitted(attemptId: String)
}