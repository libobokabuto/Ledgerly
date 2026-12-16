package com.example.shouzhang.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

private val DarkColors = darkColorScheme(
    primary = Blue,
    onPrimary = Color(0xFF0B0B0D),
    primaryContainer = BlueSoft,
    onPrimaryContainer = BlueBright,
    secondary = BlueBright,
    onSecondary = Color(0xFF0B0B0D),
    tertiary = CategoryTeal,
    onTertiary = Color(0xFF0B0B0D),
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
        shapes = ShouzhangShapes
    ) {
        // Keep the default text style family explicit so switching the system font
        // never changes text that only overrides fontSize / colour.
        CompositionLocalProvider(
            LocalTextStyle provides TextStyle(fontFamily = ShouzhangSans)
        ) {
            content()
        }
    }
}
