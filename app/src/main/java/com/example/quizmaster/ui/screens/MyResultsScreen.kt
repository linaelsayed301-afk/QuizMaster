package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizmaster.api.ApiClient
import com.google.gson.JsonElement
import kotlinx.coroutines.launch

data class MyResult(
    val resultId: Int,
    val quizTitle: String,
    val score: Double,
    val totalScore: Double,
    val submittedAt: String
)

@Composable
fun MyResultsScreen(
    token: String,
    onDashboard: () -> Unit
) {
    var results by remember { mutableStateOf<List<MyResult>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun loadResults() {
        scope.launch {
            loading = true
            error = ""

            try {
                val response = ApiClient.apiService.getMyResults(
                    "Bearer $token"
                )

                if (response.isSuccessful) {
                    val data = response.body()?.asJsonArray

                    results = data?.map { item ->
                        val obj = item.asJsonObject

                        MyResult(
                            resultId = obj.get("result_id").asInt,
                            quizTitle = obj.get("quiz_title").asString,
                            score = obj.get("score").asDouble,
                            totalScore = obj.get("total_score").asDouble,
                            submittedAt = obj.get("submitted_at").asString
                        )
                    } ?: emptyList()
                } else {
                    error = "Could not load your results. Please login again."
                }
            } catch (e: Exception) {
                error = "Connection error: ${e.message}"
            }

            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadResults()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "My Results",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error.isNotEmpty() -> {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(12.dp))

                Button(onClick = { loadResults() }) {
                    Text("Retry")
                }
            }

            results.isEmpty() -> {
                Text(
                    text = "You haven't completed any quizzes yet.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results) { result ->
                        val percentage =
                            if (result.totalScore > 0)
                                (result.score / result.totalScore * 100).toInt()
                            else 0

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = result.quizTitle,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(Modifier.height(8.dp))

                                Text("Score: ${result.score} / ${result.totalScore}")

                                Text("Percentage: $percentage%")

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = "Submitted: ${result.submittedAt}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDashboard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Dashboard")
        }
    }
}