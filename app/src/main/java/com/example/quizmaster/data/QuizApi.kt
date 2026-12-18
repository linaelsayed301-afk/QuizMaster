package com.example.quizmaster.data

import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Question
import retrofit2.Response
import retrofit2.http.*

data class CreateQuizRequest(
    val user_id: Int = 1,
    val title: String,
    val description: String,
    val duration: Int,
    val total_questions: Int = 0
)

data class OptionRequest(
    val option_text: String,
    val is_correct: Int
)

data class CreateQuestionRequest(
    val question_text: String,
    val options: List<OptionRequest>
)

interface QuizApi {

    @GET("api/quizzes")
    suspend fun getQuizzes(): List<Quiz>

    @GET("api/quizzes/{id}/questions")
    suspend fun getQuestions(
        @Path("id") quizId: Int
    ): List<Question>

    @POST("api/quizzes")
    suspend fun createQuiz(
        @Body quiz: CreateQuizRequest
    ): Response<Quiz>

    @PUT("api/quizzes/{id}")
    suspend fun updateQuiz(
        @Path("id") id: Int,
        @Body quiz: CreateQuizRequest
    ): Response<Any>

    @DELETE("api/quizzes/{id}")
    suspend fun deleteQuiz(
        @Path("id") id: Int
    ): Response<Any>

    @POST("api/quizzes/{quizId}/questions")
    suspend fun createQuestion(
        @Path("quizId") quizId: Int,
        @Body question: CreateQuestionRequest
    ): Response<Any>

    @DELETE("api/quizzes/{quizId}/questions/{questionId}")
    suspend fun deleteQuestion(
        @Path("quizId") quizId: Int,
        @Path("questionId") questionId: Int
    ): Response<Any>

    @PUT("api/quizzes/{quizId}/questions/{questionId}")
    suspend fun updateQuestion(
        @Path("quizId") quizId: Int,
        @Path("questionId") questionId: Int,
        @Body question: CreateQuestionRequest
    ): Response<Any>
}