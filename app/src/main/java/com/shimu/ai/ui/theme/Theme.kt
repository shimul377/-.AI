package com.shimu.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF8B5CF6)
val Blue = Color(0xFF3B82F6)

private val Dark = darkColorScheme(
    primary = Purple, secondary = Blue,
    background = Color(0xFF0B0B1A), surface = Color(0xFF15152B),
    onBackground = Color(0xFFEDEDFF), onSurface = Color(0xFFEDEDFF)
)
private val Light = lightColorScheme(primary = Color(0xFF6D3FE0), secondary = Color(0xFF2563EB))

@Composable
fun ShimuTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
