package com.bharatseva.hub.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SevaGreen = Color(0xFF087A45)
val SevaSaffron = Color(0xFFFF921E)

private val Light = lightColorScheme(
    primary = Color(0xFF047645), onPrimary = Color.White,
    primaryContainer = Color(0xFFE7F3E6), onPrimaryContainer = Color(0xFF063F2A),
    secondary = Color(0xFFE58312), secondaryContainer = Color(0xFFFFF1D9),
    background = Color(0xFFFEFEFC), onBackground = Color(0xFF172136),
    surface = Color.White, onSurface = Color(0xFF172136),
    surfaceVariant = Color(0xFFF3F7F4), onSurfaceVariant = Color(0xFF5C6865),
    outline = Color(0xFFE0E5E2)
)
private val Dark = darkColorScheme(
    primary = Color(0xFF6FE5B0), onPrimary = Color(0xFF10291A),
    primaryContainer = Color(0xFF244B37), onPrimaryContainer = Color(0xFFDFF7E9),
    secondary = Color(0xFFFFB569), secondaryContainer = Color(0xFF493620),
    background = Color(0xFF0E1913), onBackground = Color(0xFFECF4EE),
    surface = Color(0xFF192B24), onSurface = Color(0xFFECF4EE),
    surfaceVariant = Color(0xFF26372E), onSurfaceVariant = Color(0xFFB0C1B8),
    outline = Color(0xFF365044)
)

@Composable
fun BharatSevaTheme(preference: String = "system", content: @Composable () -> Unit) {
    val dark = when (preference) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
