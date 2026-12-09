package com.example.schooldiary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Тёмная цветовая палитра приложения
private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1120),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF052E16),
    background = Color(0xFF0F1117),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF181B24),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF232836),
    onSurfaceVariant = Color(0xFF9CA3AF)
)

@Composable
fun SchoolDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
