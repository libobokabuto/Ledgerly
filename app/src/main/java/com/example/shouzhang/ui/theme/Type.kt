@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.example.shouzhang.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.shouzhang.R

/**
 * Bundled Chinese sans (Noto Sans SC, SIL OFL) and numeral / Latin sans (Nunito, SIL OFL).
 * Both are variable fonts, so every weight comes from the same packaged file and never
 * falls back to the system font.
 */
val ShouzhangSans = FontFamily(
    Font(
        R.font.noto_sans_sc,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        R.font.noto_sans_sc,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        R.font.noto_sans_sc,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        R.font.noto_sans_sc,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

val ShouzhangNumeric = FontFamily(
    Font(
        R.font.nunito,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        R.font.nunito,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        R.font.nunito,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        R.font.nunito,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

private fun sans(
    size: Float,
    lineHeight: Float,
    weight: FontWeight
): TextStyle = TextStyle(
    fontFamily = ShouzhangSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp
)

private fun num(
    size: Float,
    lineHeight: Float,
    weight: FontWeight,
    letterSpacing: Float = 0f
): TextStyle = TextStyle(
    fontFamily = ShouzhangNumeric,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    fontFeatureSettings = "tnum"
)

/** Unified type scale used by the app UI. */
object AppType {
    // Screen and section hierarchy (Chinese / UI text: bundled Noto Sans SC).
    val ScreenTitle = sans(26f, 32f, FontWeight.Bold).copy(letterSpacing = (-0.5f).sp)
    val ScreenTitleLarge = sans(28f, 34f, FontWeight.Bold).copy(letterSpacing = (-0.6f).sp)
    val SectionTitle = sans(14f, 18f, FontWeight.SemiBold)
    val CardTitle = sans(13.5f, 18f, FontWeight.SemiBold)
    val Body = sans(13f, 19f, FontWeight.Normal)
    val BodyStrong = sans(13f, 19f, FontWeight.SemiBold)
    val Caption = sans(11f, 15f, FontWeight.Normal)
    val Micro = sans(9.5f, 12f, FontWeight.Normal)
    val Label = sans(11f, 14f, FontWeight.Medium)
    val DialogTitle = sans(18f, 24f, FontWeight.SemiBold)

    // Money hierarchy (numerals: bundled Nunito, tabular figures).
    val AmountHero = num(34f, 38f, FontWeight.Bold, letterSpacing = -1f)
    val AmountHeroFraction = num(18f, 22f, FontWeight.Bold)
    val AmountLarge = num(24f, 28f, FontWeight.Bold, letterSpacing = -0.5f)
    val AmountMedium = num(16f, 20f, FontWeight.Bold)
    val AmountSmall = num(13.5f, 18f, FontWeight.SemiBold)
    val AmountTiny = num(11f, 14f, FontWeight.SemiBold)
    val RecordAmount = num(40f, 44f, FontWeight.Bold, letterSpacing = -1f)
}

val ShouzhangTypography = Typography(
    displayLarge = sans(34f, 40f, FontWeight.Bold),
    displayMedium = sans(30f, 36f, FontWeight.Bold),
    displaySmall = sans(26f, 32f, FontWeight.Bold),
    headlineLarge = sans(26f, 32f, FontWeight.Bold),
    headlineMedium = sans(24f, 30f, FontWeight.Bold),
    headlineSmall = sans(20f, 26f, FontWeight.SemiBold),
    titleLarge = sans(18f, 24f, FontWeight.SemiBold),
    titleMedium = sans(15f, 21f, FontWeight.SemiBold),
    titleSmall = sans(13f, 18f, FontWeight.SemiBold),
    bodyLarge = sans(15f, 22f, FontWeight.Normal),
    bodyMedium = sans(13f, 19f, FontWeight.Normal),
    bodySmall = sans(11.5f, 16f, FontWeight.Normal),
    labelLarge = sans(13f, 18f, FontWeight.SemiBold),
    labelMedium = sans(11.5f, 15f, FontWeight.Medium),
    labelSmall = sans(10.5f, 14f, FontWeight.Medium)
)
