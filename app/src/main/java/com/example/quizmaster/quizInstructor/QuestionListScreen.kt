package com.example.quizmaster.quizInstructor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Question

@Composable
fun QuestionListScreen(
    quiz: Quiz,
    questions: List<Question>,
    onBackClick: () -> Unit,
    onAddQuestionClick: () -> Unit,
    onDeleteQuestion: (Question) -> Unit,
    onEditQuestion: (Question) -> Unit
) {

    val deepBlue = Color(0xFF397DAA)
    val skyBlue = Color(0xFF78BCE5)
    val iceBlue = Color(0xFFEAF6FC)
    val darkNavy = Color(0xFF243B53)
    val correctGreen = Color(0xFF2E8B57)
    val redColor = Color(0xFFD9534F)

    var questionToDelete by remember {
        mutableStateOf<Question?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBlue)
            .padding(16.dp)
    ) {

        // Back Button
        TextButton(
            onClick = onBackClick
        ) {
            Text(
                text = "← Back",
                color = deepBlue,
                fontWeight = FontWeight.Bold
            )
        }

        // Header
        Text(
            text = quiz.title,
            style = MaterialTheme.typography.headlineMedium,
            color = deepBlue,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Manage Questions",
            style = MaterialTheme.typography.titleLarge,
            color = darkNavy
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Add Question Button
        Button(
            onClick = onAddQuestionClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = skyBlue,
                contentColor = darkNavy
            )
        ) {
            Text(
                text = "+ Add Question",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (questions.isEmpty()) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📝",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No Questions Yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = deepBlue,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Add your first question to get started!",
                        color = darkNavy
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                itemsIndexed(questions) { index, question ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = "QUESTION ${index + 1}",
                                color = deepBlue,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = question.questionText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = darkNavy
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            question.options.forEachIndexed { optionIndex, option ->
                                Text(
                                    text = "${optionIndex + 1}. ${option.optionText}",
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    color = darkNavy
                                )
                            }

                            val correctOption =
                                question.options.firstOrNull {
                                    it.isCorrect == 1
                                }

                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFE6F4EA)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "✓ Correct Answer: ${correctOption?.optionText ?: "Not specified"}",
                                    modifier = Modifier.padding(10.dp),
                                    color = correctGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                // Edit Button
                                OutlinedButton(
                                    onClick = {
                                        onEditQuestion(question)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = deepBlue
                                    )
                                ) {
                                    Text(
                                        text = "✏ Edit",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Delete Button
                                Button(
                                    onClick = {
                                        questionToDelete = question
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = redColor
                                    )
                                ) {
                                    Text(
                                        text = "🗑 Delete",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Done Button
        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = deepBlue
            )
        ) {
            Text(
                text = "Done",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Delete Confirmation Dialog
    questionToDelete?.let { question ->

        AlertDialog(
            onDismissRequest = {
                questionToDelete = null
            },
            title = {
                Text(
                    text = "Delete Question?",
                    fontWeight = FontWeight.Bold,
                    color = deepBlue
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this question? This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQuestion(question)
                        questionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = redColor
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Yes, Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        questionToDelete = null
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}