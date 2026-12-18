package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.quizmaster.LocalAppLanguage

@Composable
fun StudentDashboard(
    userName: String,
    onQuizzesClick: () -> Unit,
    onResultsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
    unreadCount: Int = 0,
    onNotificationsClick: () -> Unit = {}
) {
    val isArabic = LocalAppLanguage.current == "ar"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Notifications bell
            Box {
                TextButton(onClick = onNotificationsClick) {
                    Text("🔔", fontSize = 24.sp)
                }

                if (unreadCount > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = Color.Red
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            TextButton(onClick = onProfileClick) {
                Text("👤", fontSize = 24.sp)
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
                icon = "📝",
                title = if (isArabic) "امتحن الآن" else "Take a Quiz",
                onClick = onQuizzesClick
            )

            ActionStrip(
                icon = "🏆",
                title = if (isArabic) "شوف درجاتك" else "My Results",
                onClick = onResultsClick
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