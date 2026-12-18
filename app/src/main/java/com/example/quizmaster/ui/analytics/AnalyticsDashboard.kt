package com.example.quizmaster.ui.analytics

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.quizmaster.api.ApiClient
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class StudentAnalytics(
    val name: String,
    val averageScore: Float
)

data class QuestionAnalytics(
    val question: String,
    val correctness: Float
)

private fun JsonElement?.stringValue(): String {
    return try {
        if (this == null || this.isJsonNull) "—"
        else this.asString
    } catch (e: Exception) {
        "—"
    }
}

private fun JsonElement?.floatValue(): Float {
    return try {
        if (this == null || this.isJsonNull) 0f
        else this.asFloat
    } catch (e: Exception) {
        0f
    }
}

private fun JsonObject?.field(name: String): JsonElement? {
    return this?.get(name)
}

@Composable
fun AnalyticsDashboard() {

    val context = LocalContext.current

    var averageScore by remember { mutableStateOf("—") }
    var highestScore by remember { mutableStateOf("—") }
    var lowestScore by remember { mutableStateOf("—") }
    var totalAttempts by remember { mutableStateOf("—") }

    var students by remember { mutableStateOf<List<StudentAnalytics>>(emptyList()) }
    var questions by remember { mutableStateOf<List<QuestionAnalytics>>(emptyList()) }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(refreshKey) {

        loading = true
        errorMessage = ""

        try {
            // Summary
            val summaryResponse = ApiClient.apiService.getAnalyticsSummary()

            if (summaryResponse.isSuccessful) {
                val data = summaryResponse.body()
                    ?.asJsonObject
                    ?.get("data")
                    ?.asJsonObject

                averageScore = data.field("average_score").stringValue()
                highestScore = data.field("highest_score").stringValue()
                lowestScore = data.field("lowest_score").stringValue()
                totalAttempts = data.field("total_attempts").stringValue()

                if (averageScore != "—") averageScore += "%"
                if (highestScore != "—") highestScore += "%"
                if (lowestScore != "—") lowestScore += "%"

            } else {
                errorMessage = "Could not load summary"
            }

            // Students
            val studentsResponse = ApiClient.apiService.getAnalyticsStudents()

            if (studentsResponse.isSuccessful) {
                val data = studentsResponse.body()
                    ?.asJsonObject
                    ?.get("data")
                    ?.asJsonArray

                students = data?.map { item ->
                    val obj = item.asJsonObject

                    StudentAnalytics(
                        name = obj.get("student_name").stringValue(),
                        averageScore = obj.get("average_score").floatValue()
                    )
                } ?: emptyList()
            } else {
                errorMessage += "\nCould not load students"
            }

            // Questions
            val questionsResponse = ApiClient.apiService.getAnalyticsQuestions()

            if (questionsResponse.isSuccessful) {
                val data = questionsResponse.body()
                    ?.asJsonObject
                    ?.get("data")
                    ?.asJsonArray

                questions = data?.map { item ->
                    val obj = item.asJsonObject

                    QuestionAnalytics(
                        question = obj.get("question_text").stringValue(),
                        correctness = obj.get("correctness_percentage").floatValue()
                    )
                } ?: emptyList()
            } else {
                errorMessage += "\nCould not load questions"
            }

            // Quizzes endpoint is also available for future quiz analytics.
            ApiClient.apiService.getAnalyticsQuizzes()

        } catch (e: Exception) {
            errorMessage = "Connection error: ${e.message ?: "Please check the server"}"
        }

        loading = false
    }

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

                        it.appendLine("Analytics,Value")
                        it.appendLine("Average Score,$averageScore")
                        it.appendLine("Highest Score,$highestScore")
                        it.appendLine("Lowest Score,$lowestScore")
                        it.appendLine("Total Attempts,$totalAttempts")

                        it.appendLine()
                        it.appendLine("Student,Average Score")

                        students.forEach { student ->
                            it.appendLine("\"${student.name}\",${student.averageScore}%")
                        }

                        it.appendLine()
                        it.appendLine("Question,Correctness Percentage")

                        questions.forEach { question ->
                            val safeQuestion = question.question.replace("\"", "\"\"")
                            it.appendLine("\"$safeQuestion\",${question.correctness}%")
                        }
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

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { refreshKey++ },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh Analytics")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (loading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Loading analytics data...")
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        StatCard("Average Score", averageScore)
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Highest Score", highestScore)
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Lowest Score", lowestScore)
        Spacer(modifier = Modifier.height(12.dp))

        StatCard("Total Attempts", totalAttempts)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Question Statistics",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (questions.isEmpty() && !loading) {
            Text("No question statistics available")
        }

        questions.forEach { question ->
            QuestionProgress(
                question.question,
                (question.correctness / 100f).coerceIn(0f, 1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Student Score Comparison",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (students.isEmpty() && !loading) {
            Text("No student data available")
        }

        students.forEach { student ->
            ScoreBar(
                student.name,
                student.averageScore
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                csvLauncher.launch("QuizMaster_Analytics.csv")
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export Results (CSV)")
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {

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

        Text(text = "${(percentage * 100).toInt()}% Correct")
    }
}

@Composable
fun ScoreBar(student: String, score: Float) {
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
            Text(text = "${score.toInt()}%")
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
                    .fillMaxWidth((score / 100f).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}