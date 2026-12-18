package com.example.quizmaster.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue

@Composable
fun GradingResultsScreen(
    score: Double,
    totalScore: Double,
    onRetakeExam: () -> Unit,
    onDashboard: () -> Unit,
    canRetake: Boolean = true
) {
    val percentage = if (totalScore > 0) {
        ((score / totalScore) * 100).toInt().coerceIn(0, 100)
    } else 0

    val passed = percentage >= 60

    val animatedScore by animateIntAsState(
        targetValue = percentage,
        animationSpec = tween(1500),
        label = "score"
    )

    val progress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = tween(1800),
        label = "progress"
    )

    val navy = Color(0xFF101B32)
    val cardBlue = Color(0xFF1C2B48)
    val gold = Color(0xFFF5C96A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(navy)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "QuizMaster",
            color = gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = cardBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("YOUR EXAM RESULT", color = Color.LightGray)

                Spacer(Modifier.height(15.dp))

                Text(
                    "$animatedScore%",
                    color = gold,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "Score: $score / $totalScore",
                    color = Color.White
                )

                Spacer(Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = gold,
                    trackColor = navy
                )

                Spacer(Modifier.height(25.dp))

                when {
                    percentage >= 85 -> {
                        Text("🏆", fontSize = 60.sp)
                        Text(
                            "EXCELLENT!",
                            color = gold,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Outstanding! You are a QuizMaster!",
                            color = Color.White
                        )
                    }

                    percentage >= 75 -> {
                        Text("🏆", fontSize = 60.sp)
                        Text(
                            "YOU ARE STRONG!",
                            color = gold,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Amazing work! Keep it up!",
                            color = Color.White
                        )
                    }

                    passed -> {
                        Text("⭐", fontSize = 55.sp)
                        Text(
                            "GOOD JOB!",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "You passed! Keep improving!",
                            color = Color.LightGray
                        )
                    }

                    else -> {
                        Text("💪", fontSize = 60.sp)
                        Text(
                            "DON'T GIVE UP!",
                            color = gold,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Study harder and try again. Believe in yourself!",
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        if (!passed && canRetake) {
            Button(
                onClick = onRetakeExam,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = gold,
                    contentColor = navy
                )
            ) {
                Text("Retake Exam", fontWeight = FontWeight.Bold)
            }
        }

        OutlinedButton(
            onClick = onDashboard,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            )
        ) {
            Text("Back to Dashboard")
        }
    }
}