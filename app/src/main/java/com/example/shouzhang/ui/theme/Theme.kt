package com.example.shouzhang.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Blue,
    onPrimary = Color(0xFF0B0B0D),
    primaryContainer = BlueSoft,
    onPrimaryContainer = BlueBright,
    secondary = BlueBright,
    onSecondary = Color(0xFF0B0B0D),
    background = Bg,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = Muted,
    outline = Line,
    error = Red,
    onError = Color(0xFF0B0B0D)
)

@Composable
fun ShouzhangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = ShouzhangTypography,
        content = content
    )
}
