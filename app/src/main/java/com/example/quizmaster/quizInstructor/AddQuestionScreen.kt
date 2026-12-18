package com.example.quizmaster.quizInstructor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.example.quizmaster.model.Question

@Composable
fun AddQuestionScreen(
    onBackClick: () -> Unit,
    onSaveQuestion: (String, List<String>, Int) -> Unit,
    question: Question? = null
) {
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("Back")
        }

        Text(
            text = if (question == null) "Add New Question" else "Edit Question",
            style = MaterialTheme.typography.headlineMedium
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
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Options",
            style = MaterialTheme.typography.titleLarge
        )

        options.forEachIndexed { index, option ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = correctAnswer == index,
                    onClick = { correctAnswer = index }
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