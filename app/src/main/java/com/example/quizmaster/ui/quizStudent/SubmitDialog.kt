package com.example.quizmaster.ui.quizStudent

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun SubmitDialog(
    showDialog: Boolean,
    unansweredCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,

            title = {
                Text(text = "Submit Quiz?")
            },

            text = {
                if (unansweredCount > 0) {
                    Text(
                        text = "You have $unansweredCount unanswered questions. Are you sure you want to submit?"
                    )
                } else {
                    Text(
                        text = "Are you sure you want to submit your quiz?"
                    )
                }
            },

            confirmButton = {
                TextButton(
                    onClick = onConfirm
                ) {
                    Text("Submit")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Continue Quiz")
                }
            }
        )
    }
}