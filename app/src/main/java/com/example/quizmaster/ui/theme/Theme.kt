package com.example.quizmaster.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BabyBlue,
    secondary = SkyBlue,
    tertiary = DeepBlue,
    background = DarkNavy,
    surface = Color(0xFF1D2B3D),
    onPrimary = DarkNavy,
    onSecondary = DarkNavy,
    onTertiary = White,
    onBackground = IceBlue,
    onSurface = IceBlue
)

private val LightColorScheme = lightColorScheme(
    primary = BabyBlue,
    secondary = DeepBlue,
    tertiary = SkyBlue,
    background = IceBlue,
    surface = White,
    onPrimary = DarkNavy,
    onSecondary = White,
    onTertiary = DarkNavy,
    onBackground = DarkNavy,
    onSurface = DarkNavy
)

@Composable
fun QuizMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}