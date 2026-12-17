
package com.example.quizmaster.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.RetrofitClient
import com.example.quizmaster.data.CreateQuizRequest
import com.example.quizmaster.data.CreateQuestionRequest
import com.example.quizmaster.data.OptionRequest
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuizViewModel : ViewModel() {

    private val api = RetrofitClient.api

    private val _quizzes = MutableStateFlow<List<Quiz>>(emptyList())
    val quizzes: StateFlow<List<Quiz>> = _quizzes

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadQuizzes() {
        viewModelScope.launch {
            try {
                println("QUIZ TEST: loadQuizzes started")

                _quizzes.value = api.getQuizzes()

                println("QUIZ TEST: API request successful")

                _error.value = null

            } catch (e: Exception) {
                e.printStackTrace()

                println("QUIZ TEST ERROR: ${e.message}")

                _error.value =
                    "Load quizzes failed: ${e.javaClass.simpleName}: ${e.message}"
            }
        }
    }

    fun loadQuestions(quizId: Int) {
        viewModelScope.launch {
            try {
                _questions.value = api.getQuestions(quizId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Load questions failed: ${e.message}"
            }
        }
    }

    fun addQuiz(
        title: String,
        description: String,
        duration: Int,
        totalQuestions: Int
    ) {
        viewModelScope.launch {
            try {
                val request = CreateQuizRequest(
                    title = title,
                    description = description,
                    duration = duration,
                    total_questions = totalQuestions
                )

                val response = api.createQuiz(request)

                if (response.isSuccessful) {
                    _error.value = null
                    loadQuizzes()
                } else {
                    _error.value =
                        "Create quiz failed (${response.code()}): ${response.errorBody()?.string()}"
                }

            } catch (e: Exception) {
                _error.value = "Create quiz error: ${e.message}"
            }
        }
    }

    fun updateQuiz(
        id: Int,
        title: String,
        description: String,
        duration: Int,
        totalQuestions: Int
    ) {
        viewModelScope.launch {
            try {
                val request = CreateQuizRequest(
                    title = title,
                    description = description,
                    duration = duration,
                    total_questions = totalQuestions
                )

                val response = api.updateQuiz(id, request)

                if (response.isSuccessful) {
                    _error.value = null
                    loadQuizzes()
                } else {
                    _error.value =
                        "Update quiz failed (${response.code()}): ${response.errorBody()?.string()}"
                }

            } catch (e: Exception) {
                _error.value = "Update quiz error: ${e.message}"
            }
        }
    }

    fun deleteQuiz(id: Int) {
        viewModelScope.launch {
            try {
                val response = api.deleteQuiz(id)

                if (response.isSuccessful) {
                    _error.value = null
                    loadQuizzes()
                } else {
                    _error.value =
                        "Delete quiz failed (${response.code()}): ${response.errorBody()?.string()}"
                }

            } catch (e: Exception) {
                _error.value = "Delete quiz error: ${e.message}"
            }
        }
    }

    fun addQuestion(
        quizId: Int,
        questionText: String,
        options: List<String>,
        correctAnswer: Int
    ) {
        viewModelScope.launch {
            try {
                val request = CreateQuestionRequest(
                    question_text = questionText,
                    options = options.mapIndexed { index, text ->
                        OptionRequest(
                            option_text = text,
                            is_correct = if (index == correctAnswer) 1 else 0
                        )
                    }
                )

                val response = api.createQuestion(quizId, request)

                if (response.isSuccessful) {
                    _error.value = null
                    loadQuestions(quizId)
                    loadQuizzes()
                } else {
                    _error.value =
                        "Create question failed (${response.code()}): ${response.errorBody()?.string()}"
                }

            } catch (e: Exception) {
                _error.value = "Create question error: ${e.message}"
            }
        }
    }

    fun updateQuestion(
        quizId: Int,
        id: Int,
        questionText: String,
        options: List<String>,
        correctAnswer: Int
    ) {
        viewModelScope.launch {
            try {
                val request = CreateQuestionRequest(
                    question_text = questionText,
                    options = options.mapIndexed { index, text ->
                        OptionRequest(
                            option_text = text,
                            is_correct = if (index == correctAnswer) 1 else 0
                        )
                    }
                )

                val response = api.updateQuestion(quizId, id, request)

                if (response.isSuccessful) {
                    _error.value = null
                    loadQuestions(quizId)
                    loadQuizzes()
                } else {
                    _error.value =
                        "Update question failed (${response.code()}): ${response.errorBody()?.string()}"
                }

            } catch (e: Exception) {
                _error.value = "Update question error: ${e.message}"
            }
        }
    }

    fun deleteQuestion(quizId: Int, id: Int) {
        viewModelScope.launch {
            try {
                println("DELETE TEST: Started - Quiz ID: $quizId, Question ID: $id")

                val response = api.deleteQuestion(quizId, id)

                println("DELETE TEST: Response Code = ${response.code()}")

                if (response.isSuccessful) {
                    println("DELETE TEST: SUCCESS")

                    _error.value = null
                    loadQuestions(quizId)
                    loadQuizzes()

                } else {
                    val errorMessage = response.errorBody()?.string()

                    println("DELETE TEST: ERROR = $errorMessage")

                    _error.value =
                        "Delete question failed (${response.code()}): $errorMessage"
                }

            } catch (e: Exception) {
                e.printStackTrace()
                println("DELETE TEST: EXCEPTION = ${e.message}")

                _error.value = "Delete question error: ${e.message}"
            }
        }
    }
    fun clearError() {
        _error.value = null
    }
}
