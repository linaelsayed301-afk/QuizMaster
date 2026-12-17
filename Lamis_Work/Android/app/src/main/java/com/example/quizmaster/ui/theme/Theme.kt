package com.example.quizmaster.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = DeepBlue,
    secondary = SkyBlue,
    background = IceBlue,
    surface = White,
    onPrimary = White,
    onSecondary = DarkNavy,
    onBackground = DarkNavy,
    onSurface = DarkNavy
)

private val DarkColors = darkColorScheme(
    primary = BabyBlue,
    secondary = SkyBlue,
    background = DarkNavy,
    surface = DeepBlue,
    onPrimary = DarkNavy,
    onSecondary = DarkNavy,
    onBackground = White,
    onSurface = White
)

@Composable
fun QuizMasterTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}