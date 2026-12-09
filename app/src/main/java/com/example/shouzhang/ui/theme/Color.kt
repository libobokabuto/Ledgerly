package com.example.shouzhang.ui.theme

import androidx.compose.ui.graphics.Color

val Bg: Color get() = if (ThemeState.oledBlack) Color.Black else Color(0xFF0B0B0D)
val Surface: Color get() = if (ThemeState.oledBlack) Color(0xFF0A0A0C) else Color(0xFF161618)
val SurfaceHigh: Color get() = if (ThemeState.oledBlack) Color(0xFF101012) else Color(0xFF1A1A1D)

val Ink = Color(0xFFF4F4F6)
val Muted = Color(0xFF9A9CA4)
val Faint = Color(0xFF6F717A)

val Blue = Color(0xFF5B8DEF)
val BlueBright = Color(0xFF6EA8FF)
val BlueSoft = Color(0x245B8DEF)
val Amber = Color(0xFFD99A5B)
val AmberSoft = Color(0x1AD99A5B)
val Red = Color(0xFFE57366)
val Positive = Color(0xFF8CB4FF)

val Line = Color(0x12FFFFFF)
val LineSoft = Color(0x0EFFFFFF)
val White07 = Color(0x12FFFFFF)
val White10 = Color(0x1AFFFFFF)
