package com.example.quizmaster.ui.available

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizmaster.LocalAppLanguage

data class QuizUiModel(
    val id: Int,
    val title: String,
    val description: String?,
    val durationMinutes: Int,
    val totalQuestions: Int
)

@Composable
fun AvailableQuizzesScreen(
    quizzes: List<QuizUiModel>,
    onQuizClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = LocalAppLanguage.current == "ar"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(if (isArabic) "رجوع" else "Back")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (isArabic) "الاختبارات المتاحة" else "Available Quizzes",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (quizzes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isArabic)
                        "لا توجد اختبارات متاحة حاليًا"
                    else
                        "No quizzes available right now",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quizzes) { quiz ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = quiz.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            quiz.description?.takeIf { it.isNotBlank() }?.let {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (isArabic)
                                    "المدة: ${quiz.durationMinutes} دقيقة"
                                else
                                    "Duration: ${quiz.durationMinutes} minutes"
                            )

                            Text(
                                text = if (isArabic)
                                    "عدد الأسئلة: ${quiz.totalQuestions}"
                                else
                                    "Questions: ${quiz.totalQuestions}"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onQuizClick(quiz.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isArabic) "ابدأ الاختبار" else "Start Quiz")
                            }
                        }
                    }
                }
            }
        }
    }
}