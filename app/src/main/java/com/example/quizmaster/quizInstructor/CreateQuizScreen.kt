package com.example.quizmaster.quizInstructor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizmaster.model.Quiz
import androidx.compose.foundation.background

@Composable
fun CreateQuizScreen(
    onBackClick: () -> Unit,
    onSaveQuiz: (String, String, Int, Int) -> Unit,
    quiz: Quiz? = null
) {
    val colors = MaterialTheme.colorScheme

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        focusedLabelColor = colors.primary,
        unfocusedLabelColor = colors.onSurfaceVariant,
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outline,
        cursorColor = colors.primary,
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface
    )

    var title by remember(quiz) {
        mutableStateOf(quiz?.title ?: "")
    }

    var description by remember(quiz) {
        mutableStateOf(quiz?.description ?: "")
    }

    var duration by remember(quiz) {
        mutableStateOf(quiz?.duration?.toString() ?: "")
    }

    var totalQuestions by remember(quiz) {
        mutableStateOf(quiz?.totalQuestions?.toString() ?: "")
    }

    var titleError by remember { mutableStateOf(false) }
    var durationError by remember { mutableStateOf(false) }
    var questionsError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = colors.primary)
        }

        Text(
            text = if (quiz == null) "Create Quiz" else "Edit Quiz",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = false
            },
            label = { Text("Quiz Title") },
            isError = titleError,
            supportingText = {
                if (titleError) Text("Title cannot be empty")
            },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = duration,
            onValueChange = {
                duration = it
                durationError = false
            },
            label = { Text("Duration (minutes)") },
            isError = durationError,
            supportingText = {
                if (durationError) Text("Enter a valid duration greater than 0")
            },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = totalQuestions,
            onValueChange = {
                totalQuestions = it
                questionsError = false
            },
            label = { Text("Total Questions") },
            isError = questionsError,
            supportingText = {
                if (questionsError) Text("Enter at least 1 question")
            },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val validDuration = duration.toIntOrNull()
                val validQuestions = totalQuestions.toIntOrNull()

                titleError = title.isBlank()
                durationError = validDuration == null || validDuration <= 0
                questionsError = validQuestions == null || validQuestions <= 0

                if (!titleError && !durationError && !questionsError) {
                    onSaveQuiz(
                        title.trim(),
                        description.trim(),
                        validDuration!!,
                        validQuestions!!
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Quiz")
        }
    }
}