package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizmaster.LocalAppLanguage

@Composable
fun InstructorDashboard(
    userName: String,
    onCreateQuizClick: () -> Unit,
    onManageQuizzesClick: () -> Unit,
    onResultsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit
) {
    val isArabic = LocalAppLanguage.current == "ar"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onProfileClick) {
                Text("👤")
            }
        }

        Spacer(modifier = Modifier.height(45.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxWidth(0.78f)
                .align(Alignment.End),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ActionStrip(
                icon = "➕",
                title = if (isArabic) "حط امتحان جديد" else "Create a Quiz",
                onClick = onCreateQuizClick
            )

            ActionStrip(
                icon = "📚",
                title = if (isArabic) "إدارة الامتحانات" else "Manage Quizzes",
                onClick = onManageQuizzesClick
            )

            ActionStrip(
                icon = "📊",
                title = if (isArabic) "درجات الطلاب" else "Student Results",
                onClick = onResultsClick
            )

            ActionStrip(
                icon = "📈",
                title = if (isArabic) "التحليلات" else "Analytics",
                onClick = onAnalyticsClick
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(if (isArabic) "تسجيل الخروج" else "Logout")
        }
    }
}

@Composable
private fun ActionStrip(
    icon: String,
    title: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(icon, style = MaterialTheme.typography.titleLarge)

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}