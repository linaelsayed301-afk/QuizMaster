package com.example.quizmaster.ui.quizStudent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizmaster.api.ApiClient
import com.example.quizmaster.api.AttemptAnswer
import com.example.quizmaster.api.SubmitAttemptRequest
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.ui.screens.GradingResultsScreen
import com.example.quizmaster.viewmodel.QuizViewModel
import kotlinx.coroutines.launch

@Composable
fun StudentQuizFlow(
    userId: Int,
    onBackClick: () -> Unit,
    vm: QuizViewModel = viewModel()
) {
    val quizzes by vm.quizzes.collectAsState()
    val questions by vm.questions.collectAsState()
    val error by vm.error.collectAsState()

    val scope = rememberCoroutineScope()

    var selectedQuiz by remember { mutableStateOf<Quiz?>(null) }
    var showResults by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0.0) }
    var totalScore by remember { mutableStateOf(0.0) }
    var submitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    BackHandler {
        when {
            showResults -> {
                showResults = false
                selectedQuiz = null
            }
            selectedQuiz != null -> selectedQuiz = null
            else -> onBackClick()
        }
    }

    LaunchedEffect(Unit) {
        vm.loadQuizzes()
    }

    LaunchedEffect(selectedQuiz?.id) {
        selectedQuiz?.let {
            showResults = false
            submitError = null
            vm.loadQuestions(it.id)
        }
    }

    if (showResults) {
        GradingResultsScreen(
            score = score,
            totalScore = totalScore,
            onRetakeExam = {
                showResults = false
                submitError = null
            },
            onDashboard = {
                showResults = false
                selectedQuiz = null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedQuiz == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Available Quizzes",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onBackClick) {
                    Text("Back")
                }
            }

            if (error != null) {
                Text(
                    error ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (quizzes.isEmpty()) {
                Text("No quizzes available yet.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(quizzes) { quiz ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedQuiz = quiz
                                }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    quiz.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(quiz.description ?: "")
                                Text("Duration: ${quiz.duration} minutes")
                                Text("Questions: ${quiz.totalQuestions}")
                            }
                        }
                    }
                }
            }
        } else {
            TextButton(
                onClick = { selectedQuiz = null }
            ) {
                Text("Back to quizzes")
            }

            if (questions.isEmpty()) {
                Text("Loading questions...")
            } else {
                val uiQuestions = questions.map { question ->
                    QuestionUiModel(
                        id = question.id.toString(),
                        questionText = question.questionText,
                        options = question.options.map { it.optionText }
                    )
                }

                if (submitError != null) {
                    Text(
                        submitError ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                QuizScreen(
                    quizTitle = selectedQuiz!!.title,
                    durationSeconds = selectedQuiz!!.duration * 60,
                    questions = uiQuestions,
                    onSubmit = { answers ->
                        if (!submitting) {
                            submitting = true
                            submitError = null

                            scope.launch {
                                try {
                                    val requestAnswers = questions.mapIndexed { index, question ->
                                        val selectedText = answers[index]

                                        val selectedOption = question.options
                                            .firstOrNull {
                                                it.optionText == selectedText
                                            }

                                        AttemptAnswer(
                                            question_id = question.id,
                                            option_id = selectedOption?.id
                                        )
                                    }

                                    val response = ApiClient.apiService.submitAttempt(
                                        quizId = selectedQuiz!!.id,
                                        request = SubmitAttemptRequest(
                                            user_id = userId,
                                            answers = requestAnswers
                                        )
                                    )

                                    if (response.isSuccessful && response.body() != null) {
                                        val result = response.body()!!

                                        score = result.score
                                        totalScore = result.total_score
                                        showResults = true
                                    } else {
                                        submitError =
                                            "Failed to submit quiz: ${response.code()}"
                                    }
                                } catch (e: Exception) {
                                    submitError =
                                        e.message ?: "Connection error"
                                } finally {
                                    submitting = false
                                }
                            }
                        }
                    }
                )

                if (submitting) {
                    CircularProgressIndicator()
                    Text("Submitting your answers...")
                }
            }
        }
    }
}