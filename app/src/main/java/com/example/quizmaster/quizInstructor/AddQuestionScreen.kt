package com.example.quizmaster.quizInstructor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizmaster.model.Question
import androidx.compose.foundation.background

@Composable
fun AddQuestionScreen(
    onBackClick: () -> Unit,
    onSaveQuestion: (String, List<String>, Int) -> Unit,
    question: Question? = null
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

    var questionText by remember(question) {
        mutableStateOf(question?.questionText ?: "")
    }

    val options = remember(question) {
        mutableStateListOf(
            *(question?.options?.map { it.optionText }?.toTypedArray()
                ?: arrayOf("", "", "", ""))
        )
    }

    var correctAnswer by remember(question) {
        mutableIntStateOf(
            question?.options?.indexOfFirst { it.isCorrect == 1 }
                ?.takeIf { it >= 0 } ?: 0
        )
    }

    var questionError by remember { mutableStateOf(false) }

    val optionErrors = remember {
        mutableStateListOf(false, false, false, false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text(
                text = "Back",
                color = colors.primary
            )
        }

        Text(
            text = if (question == null) "Add New Question" else "Edit Question",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = questionText,
            onValueChange = {
                questionText = it
                questionError = false
            },
            label = { Text("Question") },
            isError = questionError,
            supportingText = {
                if (questionError) {
                    Text("Question cannot be empty")
                }
            },
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Options",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground
        )

        options.forEachIndexed { index, option ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = correctAnswer == index,
                    onClick = { correctAnswer = index },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = colors.primary,
                        unselectedColor = colors.onSurfaceVariant
                    )
                )

                OutlinedTextField(
                    value = option,
                    onValueChange = {
                        options[index] = it
                        optionErrors[index] = false
                    },
                    label = { Text("Option ${index + 1}") },
                    isError = optionErrors[index],
                    supportingText = {
                        if (optionErrors[index]) {
                            Text("This option cannot be empty")
                        }
                    },
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                questionError = questionText.isBlank()

                options.forEachIndexed { index, option ->
                    optionErrors[index] = option.isBlank()
                }

                if (!questionError && options.none { it.isBlank() }) {
                    onSaveQuestion(
                        questionText.trim(),
                        options.map { it.trim() },
                        correctAnswer
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Question")
        }
    }
}