package com.example.myapplication

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun AnalyticsDashboard() {

    val context = LocalContext.current

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->

        if (uri != null) {

            try {
                val writer = context.contentResolver
                    .openOutputStream(uri)
                    ?.bufferedWriter(Charsets.UTF_8)

                if (writer != null) {

                    writer.use {

                        it.appendLine("Student,Score")
                        it.appendLine("Student 1,90")
                        it.appendLine("Student 2,75")
                        it.appendLine("Student 3,85")
                        it.appendLine("Student 4,60")
                        it.appendLine("Student 5,95")

                        it.appendLine()
                        it.appendLine("Analytics,Value")
                        it.appendLine("Average Score,80%")
                        it.appendLine("Highest Score,100%")
                        it.appendLine("Lowest Score,50%")
                        it.appendLine("Total Attempts,25")

                        it.appendLine()
                        it.appendLine("Question,Correct Rate")
                        it.appendLine("Question 1,90%")
                        it.appendLine("Question 2,60%")
                        it.appendLine("Question 3,80%")
                    }

                    Toast.makeText(
                        context,
                        "CSV file saved successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    Toast.makeText(
                        context,
                        "Could not create file",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    "Export failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "QuizMaster Analytics",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        StatCard("Average Score", "80%")
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Highest Score", "100%")
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Lowest Score", "50%")
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Total Attempts", "25")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Question Statistics",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        QuestionProgress("Question 1", 0.9f)
        QuestionProgress("Question 2", 0.6f)
        QuestionProgress("Question 3", 0.8f)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Student Score Comparison",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        ScoreBar("Student 1", 90)
        ScoreBar("Student 2", 75)
        ScoreBar("Student 3", 85)
        ScoreBar("Student 4", 60)
        ScoreBar("Student 5", 95)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                csvLauncher.launch("QuizMaster_Results.csv")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export Results (CSV)")
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun QuestionProgress(question: String, percentage: Float) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(text = question)

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${(percentage * 100).toInt()}% Correct"
        )
    }
}

@Composable
fun ScoreBar(student: String, score: Int) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = student)
            Text(text = "$score%")
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(score / 100f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}