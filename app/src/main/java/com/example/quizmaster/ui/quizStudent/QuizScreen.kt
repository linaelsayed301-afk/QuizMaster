package com.example.quizmaster.ui.quizStudent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

data class QuestionUiModel(
    val id: String,
    val questionText: String,
    val options: List<String>
)
@Composable
fun QuizScreen(
    quizTitle: String,
    durationSeconds: Int,
    questions: List<QuestionUiModel>,
    onSubmit: (Map<Int, String>) -> Unit,
    viewModel: QuizViewModel = viewModel()
) {
    var showSubmitDialog by remember {
        mutableStateOf(false)
    }

    val latestOnSubmit by rememberUpdatedState(onSubmit)

    // Start or reset the attempt when this quiz screen opens.
    LaunchedEffect(quizTitle, durationSeconds) {
        viewModel.resetQuiz(durationSeconds)
    }

    // The ViewModel owns the countdown.
    LaunchedEffect(
        viewModel.hasStarted,
        viewModel.remainingSeconds,
        viewModel.isSubmitted
    ) {
        if (
            viewModel.hasStarted &&
            viewModel.remainingSeconds > 0 &&
            !viewModel.isSubmitted
        ) {
            delay(1000)
            viewModel.tick()
        } else if (
            viewModel.hasStarted &&
            viewModel.remainingSeconds == 0 &&
            !viewModel.isSubmitted
        ) {
            viewModel.submitQuiz()
            latestOnSubmit(viewModel.getAnswers())
        }
    }

    if (questions.isEmpty()) {
        Text("No questions available.")
        return
    }

    val currentQuestion = viewModel.currentQuestion
        .coerceIn(0, questions.lastIndex)

    val unansweredCount =
        viewModel.getUnansweredCount(questions.size)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = quizTitle,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Time remaining")

            QuizTimer(
                remainingSeconds = viewModel.remainingSeconds
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        QuestionCard(
            questionNumber = currentQuestion + 1,
            totalQuestions = questions.size,
            questionText = questions[currentQuestion].questionText,
            options = questions[currentQuestion].options,
            selectedOption = viewModel.answers[currentQuestion],
            onOptionSelected = { selected ->
                viewModel.selectAnswer(currentQuestion, selected)
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        QuestionNavigator(
            totalQuestions = questions.size,
            currentQuestion = currentQuestion,
            answeredQuestions = viewModel.answers.keys.toSet(),
            onQuestionSelected = { selected ->
                viewModel.goToQuestion(selected, questions.size)
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.previousQuestion()
                },
                enabled = currentQuestion > 0 && !viewModel.isSubmitted
            ) {
                Text("Previous")
            }

            Button(
                onClick = {
                    if (currentQuestion < questions.lastIndex) {
                        viewModel.nextQuestion(questions.size)
                    } else {
                        showSubmitDialog = true
                    }
                },
                enabled = !viewModel.isSubmitted
            ) {
                Text(
                    if (currentQuestion == questions.lastIndex) {
                        "Finish"
                    } else {
                        "Next"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                showSubmitDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isSubmitted
        ) {
            Text("Submit Quiz")
        }
    }

    SubmitDialog(
        showDialog = showSubmitDialog && !viewModel.isSubmitted,
        unansweredCount = unansweredCount,
        onDismiss = {
            showSubmitDialog = false
        },
        onConfirm = {
            showSubmitDialog = false

            if (!viewModel.isSubmitted) {
                viewModel.submitQuiz()
                onSubmit(viewModel.getAnswers())
            }
        }
    )
}