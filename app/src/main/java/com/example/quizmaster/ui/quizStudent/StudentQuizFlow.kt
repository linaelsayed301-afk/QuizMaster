package com.example.quizmaster.ui.quizStudent

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.viewmodel.QuizViewModel
import com.example.quizmaster.ui.screens.GradingResultsScreen

@Composable
fun StudentQuizFlow(
    onBackClick: () -> Unit,
    vm: QuizViewModel = viewModel()
) {
    val quizzes by vm.quizzes.collectAsState()
    val questions by vm.questions.collectAsState()
    val error by vm.error.collectAsState()

    var selectedQuiz by remember { mutableStateOf<Quiz?>(null) }
    var showResults by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0.0) }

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
            vm.loadQuestions(it.id)
        }
    }

    if (showResults) {
        GradingResultsScreen(
            score = score,
            totalScore = questions.size.toDouble(),
            onRetakeExam = {
                showResults = false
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
                Text("Available Quizzes", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onBackClick) {
                    Text("Back")
                }
            }

            if (error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error)
            }

            if (quizzes.isEmpty()) {
                Text("No quizzes available yet.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(quizzes) { quiz ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedQuiz = quiz }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(quiz.title, style = MaterialTheme.typography.titleMedium)
                                Text(quiz.description ?: "")
                                Text("Duration: ${quiz.duration} minutes")
                                Text("Questions: ${quiz.totalQuestions}")
                            }
                        }
                    }
                }
            }
        } else {
            TextButton(onClick = { selectedQuiz = null }) {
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

                QuizScreen(
                    quizTitle = selectedQuiz!!.title,
                    durationSeconds = selectedQuiz!!.duration * 60,
                    questions = uiQuestions,
                    onSubmit = { answers ->
                        score = questions.mapIndexed { index, question ->
                            val selectedAnswer = answers[index]
                            val correctAnswer = question.options
                                .firstOrNull { it.isCorrect == 1 }
                                ?.optionText

                            if (selectedAnswer != null &&
                                selectedAnswer == correctAnswer
                            ) 1.0 else 0.0
                        }.sum()

                        showResults = true
                    }
                )
            }
        }
    }
}