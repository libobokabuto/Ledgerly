package com.example.shouzhang.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// Surfaces
val Bg: Color get() = if (ThemeState.oledBlack) Color.Black else Color(0xFF0B0B0D)
val Surface: Color get() = if (ThemeState.oledBlack) Color(0xFF0A0A0C) else Color(0xFF161618)
val SurfaceHigh: Color get() = if (ThemeState.oledBlack) Color(0xFF101012) else Color(0xFF1A1A1D)

// Text
val Ink = Color(0xFFF4F4F6)
val Muted = Color(0xFF9A9CA4)
// Kept just above 4.5:1 on Surface / SurfaceHigh / Bg for the many 10–11sp captions.
val Faint = Color(0xFF8A8C95)

// Brand and semantic accents
val Blue = Color(0xFF5B8DEF)
val BlueBright = Color(0xFF6EA8FF)
val BlueSoft = Color(0x245B8DEF)
val Amber = Color(0xFFD99A5B)
val AmberSoft = Color(0x1AD99A5B)
val Red = Color(0xFFE57366)
val Positive = Color(0xFF8FC7A6)

val ExpenseColor = Ink
val IncomeColor = Positive
val WarningColor = Amber
val DangerColor = Red

// Strokes / lines
val Line = Color(0x12FFFFFF)
val LineSoft = Color(0x0EFFFFFF)
val White07 = Color(0x12FFFFFF)
val White10 = Color(0x1AFFFFFF)

// 10 low-saturation category accents. Used in small areas only: ticket amount
// panels, icon tiles and charts. Never as full-screen saturated blocks.
val CategoryClay = Color(0xFFB08B72)
val CategorySage = Color(0xFF93AD93)
val CategoryRose = Color(0xFFB58C8C)
val CategorySteel = Color(0xFF86A2BD)
val CategoryLavender = Color(0xFF9C94BA)
val CategoryOchre = Color(0xFFB7A477)
val CategoryTeal = Color(0xFF82AAA6)
val CategoryMauve = Color(0xFFAE93AC)
val CategoryOlive = Color(0xFFA3A67F)
val CategorySlate = Color(0xFF929CAB)

val CategoryPalette = listOf(
    CategoryClay,
    CategorySage,
    CategoryRose,
    CategorySteel,
    CategoryLavender,
    CategoryOchre,
    CategoryTeal,
    CategoryMauve,
    CategoryOlive,
    CategorySlate
)

private val NamedCategoryAccents = mapOf(
    "餐饮" to CategoryClay,
    "咖啡" to CategoryOchre,
    "交通" to CategorySteel,
    "购物" to CategoryRose,
    "居住" to CategoryLavender,
    "工资" to CategorySage,
    "奖金" to CategorySage,
    "退款" to CategoryTeal,
    "理财" to CategoryOlive,
    "其他收入" to CategorySage,
    "其他" to CategorySlate
)

private val NamedBrandAccents = mapOf(
    "netflix" to CategoryRose,
    "telegram" to CategorySteel,
    "claude" to CategoryClay,
    "spotify" to CategorySage,
    "youtube" to CategoryRose,
    "网易云" to CategoryClay,
    "星巴克" to CategorySage,
    "瑞幸" to CategorySteel,
    "美团" to CategoryOchre,
    "京东" to CategoryRose,
    "淘宝" to CategoryOchre,
    "滴滴" to CategoryOchre
)

private fun parseHex(hex: String?): Color? = runCatching {
    Color(android.graphics.Color.parseColor(hex ?: "#929CAB"))
}.getOrNull()

private fun hsvOf(color: Color): Pair<Float, Float> {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val saturation = if (max <= 0f) 0f else delta / max
    val hue = when {
        delta <= 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    return hue.let { if (it < 0f) it + 360f else it } to saturation
}

private fun nearestAccent(color: Color): Color {
    val (hue, saturation) = hsvOf(color)
    if (saturation < 0.08f) return CategorySlate
    return CategoryPalette.minByOrNull { paletteColor ->
        val (paletteHue, _) = hsvOf(paletteColor)
        val diff = abs(hue - paletteHue)
        minOf(diff, 360f - diff)
    } ?: CategorySlate
}

/** Maps any stored category colour / name onto the low-saturation token palette. */
fun categoryAccent(colorHex: String? = null, name: String? = null): Color {
    if (name != null) {
        NamedCategoryAccents[name]?.let { return it }
    }
    parseHex(colorHex)?.let { return nearestAccent(it) }
    if (!name.isNullOrBlank()) {
        return CategoryPalette[(name.hashCode() and Int.MAX_VALUE) % CategoryPalette.size]
    }
    return CategorySlate
}

/** Stable low-saturation accent for merchants / subscriptions. */
fun brandAccent(seed: String, fallbackHex: String? = null): Color {
    val lower = seed.lowercase()
    NamedBrandAccents.entries.firstOrNull { lower.contains(it.key) }?.let { return it.value }
    parseHex(fallbackHex)?.let { return nearestAccent(it) }
    return CategoryPalette[(seed.hashCode() and Int.MAX_VALUE) % CategoryPalette.size]
}
