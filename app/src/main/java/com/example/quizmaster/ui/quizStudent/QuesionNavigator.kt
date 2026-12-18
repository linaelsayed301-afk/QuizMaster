package com.example.quizmaster.ui.quizStudent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuestionNavigator(
    totalQuestions: Int,
    currentQuestion: Int,
    answeredQuestions: Set<Int>,
    onQuestionSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {

        Text(text = "Questions")

        val columns = 5

        (0 until totalQuestions step columns).forEach { start ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                for (number in start until minOf(start + columns, totalQuestions)) {

                    if (number == currentQuestion) {
                        Button(
                            onClick = {
                                onQuestionSelected(number)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .size(48.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text("${number + 1}")
                        }

                    } else {
                        OutlinedButton(
                            onClick = {
                                onQuestionSelected(number)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .size(48.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (number in answeredQuestions) {
                                    "✓ ${number + 1}"
                                } else {
                                    "${number + 1}"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}