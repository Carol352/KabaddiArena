package com.kabaddiarena.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Color(0xFFD96B27),
    onPrimary = Color.White,
    secondary = Color(0xFF1D6F62),
    onSecondary = Color.White,
    background = Color(0xFFF7F2E8),
    surface = Color(0xFFFFFCF5),
    onSurface = Color(0xFF101820),
    tertiary = Color(0xFF3658A8)
)

@Composable
fun KabaddiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = MaterialTheme.typography,
        content = content
    )
}
