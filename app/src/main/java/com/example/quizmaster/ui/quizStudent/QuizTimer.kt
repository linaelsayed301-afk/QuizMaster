package com.example.quizmaster.ui.quizStudent

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun QuizTimer(
    remainingSeconds: Int
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    val timerText = "%02d:%02d".format(minutes, seconds)

    Text(
        text = timerText,
        fontSize = 24.sp,
        color = if (remainingSeconds <= 60) {
            Color.Red
        } else {
            Color.Black
        }
    )
}