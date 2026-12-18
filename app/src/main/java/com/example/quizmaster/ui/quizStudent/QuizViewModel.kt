package com.example.quizmaster.ui.quizStudent

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class QuizViewModel : ViewModel() {

    var currentQuestion by mutableIntStateOf(0)
        private set

    var remainingSeconds by mutableIntStateOf(0)
        private set

    var isSubmitted by mutableStateOf(false)
        private set

    var hasStarted by mutableStateOf(false)
        private set

    val answers = mutableStateMapOf<Int, String>()

    fun startQuiz(durationSeconds: Int) {
        if (!hasStarted && !isSubmitted) {
            remainingSeconds = durationSeconds
            hasStarted = true
        }
    }

    fun selectAnswer(questionIndex: Int, selectedOption: String) {
        if (!isSubmitted) {
            answers[questionIndex] = selectedOption
        }
    }

    fun goToQuestion(index: Int, totalQuestions: Int) {
        if (index in 0 until totalQuestions && !isSubmitted) {
            currentQuestion = index
        }
    }

    fun nextQuestion(totalQuestions: Int) {
        if (currentQuestion < totalQuestions - 1) {
            currentQuestion++
        }
    }

    fun previousQuestion() {
        if (currentQuestion > 0) {
            currentQuestion--
        }
    }

    fun tick() {
        if (remainingSeconds > 0 && !isSubmitted) {
            remainingSeconds--
        }
    }

    fun submitQuiz() {
        isSubmitted = true
    }

    fun getUnansweredCount(totalQuestions: Int): Int {
        return totalQuestions - answers.size
    }

    fun getAnswers(): Map<Int, String> {
        return answers.toMap()
    }

    fun resetQuiz(durationSeconds: Int) {
        currentQuestion = 0
        remainingSeconds = durationSeconds
        isSubmitted = false
        hasStarted = true
        answers.clear()
    }

}