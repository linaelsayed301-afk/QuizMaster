package com.example.quizmaster.navigation

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizmaster.ui.available.AvailableQuizzesScreen
import com.example.quizmaster.ui.available.QuizUiModel
import com.example.quizmaster.ui.quiz.QuizScreen
import com.example.quizmaster.ui.quiz.QuestionUiModel

@Composable
fun QuizMasterNavigation() {

    var selectedQuizId by remember {
        mutableStateOf<String?>(null)
    }

    var quizSubmitted by remember {
        mutableStateOf(false)
    }

    val quizzes = listOf(
        QuizUiModel(
            id = "quiz1",
            title = "Programming Basics",
            courseName = "Computer Science",
            durationMinutes = 10,
            questionCount = 3
        ),
        QuizUiModel(
            id = "quiz2",
            title = "Database Quiz",
            courseName = "Database",
            durationMinutes = 15,
            questionCount = 3
        )
    )

    val questions = listOf(
        QuestionUiModel(
            id = "q1",
            questionText = "What does CPU stand for?",
            options = listOf(
                "Central Processing Unit",
                "Computer Personal Unit",
                "Central Program Utility",
                "Control Processing User"
            )
        ),
        QuestionUiModel(
            id = "q2",
            questionText = "Which language is used for Android development?",
            options = listOf(
                "Kotlin",
                "HTML",
                "SQL",
                "CSS"
            )
        ),
        QuestionUiModel(
            id = "q3",
            questionText = "What does RAM stand for?",
            options = listOf(
                "Random Access Memory",
                "Read Access Machine",
                "Run Active Memory",
                "Remote Access Module"
            )
        )
    )

    val selectedQuiz = quizzes.find {
        it.id == selectedQuizId
    }

    when {
        quizSubmitted -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Quiz Submitted Successfully!",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        quizSubmitted = false
                        selectedQuizId = null
                    }
                ) {
                    Text("Back to Available Quizzes")
                }
            }
        }

        selectedQuiz != null -> {
            QuizScreen(
                quizTitle = selectedQuiz.title,
                durationSeconds = selectedQuiz.durationMinutes * 60,
                questions = questions,
                onSubmit = {
                    quizSubmitted = true
                }
            )
        }

        else -> {
            AvailableQuizzesScreen(
                quizzes = quizzes,
                onQuizClick = { quizId ->
                    selectedQuizId = quizId
                }
            )
        }
    }
}