package com.example.quizmaster.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101B32)
private val CardBlue = Color(0xFF1C2B48)
private val Gold = Color(0xFFF5C96A)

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
    } else {
        0
    }

    val passed = percentage >= 60
    val excellent = percentage >= 85
    val trophy = percentage >= 75

    val animatedScore by animateIntAsState(
        targetValue = percentage,
        animationSpec = tween(1500),
        label = "scoreAnimation"
    )

    val progress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = tween(1800),
        label = "progressAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "QuizMaster",
            color = Gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(25.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = CardBlue
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "YOUR EXAM RESULT",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    text = "$animatedScore%",
                    color = Gold,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "Score: $score / $totalScore",
                    color = Color.White,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Gold,
                    trackColor = Navy
                )

                Spacer(Modifier.height(25.dp))

                when {
                    excellent -> {
                        Text("🏆", fontSize = 65.sp)
                        Text(
                            "EXCELLENT!",
                            color = Gold,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Outstanding! You are a QuizMaster!",
                            color = Color.White
                        )
                    }

                    trophy -> {
                        Text("🏆", fontSize = 60.sp)
                        Text(
                            "YOU ARE STRONG!",
                            color = Gold,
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
                            color = Gold,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "You are strong! Study harder and try again. Believe in yourself!",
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
                    containerColor = Gold,
                    contentColor = Navy
                )
            ) {
                Text(
                    "Retake Exam",
                    fontWeight = FontWeight.Bold
                )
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