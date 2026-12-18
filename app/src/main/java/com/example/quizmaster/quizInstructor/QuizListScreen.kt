package com.example.quizmaster.quizInstructor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.quizmaster.model.Quiz
import androidx.compose.foundation.lazy.items
@Composable
fun QuizListScreen(
    quizzes: List<Quiz>,
    onCreateQuizClick: () -> Unit,
    onDeleteQuiz: (Quiz) -> Unit,
    onEditQuiz: (Quiz) -> Unit,
    onQuizClick: (Quiz) -> Unit
) {

    val iceBlue = Color(0xFFEAF6FC)
    val babyBlue = Color(0xFFA7D8F0)
    val skyBlue = Color(0xFF78BCE5)
    val deepBlue = Color(0xFF397DAA)
    val darkNavy = Color(0xFF243B53)
    val redColor = Color(0xFFD9534F)

    var quizToDelete by remember {
        mutableStateOf<Quiz?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iceBlue)
            .padding(16.dp)
    ) {

        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = deepBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Welcome to QuizMaster!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Create and manage your quizzes easily.",
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Total Quizzes: ${quizzes.size}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Create Quiz Button
        Button(
            onClick = onCreateQuizClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = skyBlue,
                contentColor = darkNavy
            )
        ) {
            Text(
                text = "+ Create New Quiz",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "My Quizzes",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = darkNavy
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (quizzes.isEmpty()) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎓",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No Quizzes Yet!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = deepBlue
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Start your learning journey by creating your first quiz.",
                        color = darkNavy
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(quizzes) { quiz ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onQuizClick(quiz)
                            },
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
                                text = quiz.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = deepBlue
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = quiz.description
                                    ?: "No description available",
                                color = darkNavy
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = iceBlue
                                ) {
                                    Text(
                                        text = "⏱ ${quiz.duration} min",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 6.dp
                                        ),
                                        color = darkNavy
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = babyBlue
                                ) {
                                    Text(
                                        text = "📝 ${quiz.totalQuestions} Questions",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 6.dp
                                        ),
                                        color = darkNavy
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                // Edit Button
                                OutlinedButton(
                                    onClick = {
                                        onEditQuiz(quiz)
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
                                        quizToDelete = quiz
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
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    quizToDelete?.let { quiz ->

        AlertDialog(
            onDismissRequest = {
                quizToDelete = null
            },
            title = {
                Text(
                    text = "Delete Quiz?",
                    fontWeight = FontWeight.Bold,
                    color = deepBlue
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${quiz.title}\"? This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQuiz(quiz)
                        quizToDelete = null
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
                        quizToDelete = null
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