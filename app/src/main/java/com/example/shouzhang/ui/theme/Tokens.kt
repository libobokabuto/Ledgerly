package com.example.shouzhang.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Spacing scale (4dp base). */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

/** Corner radii. Tickets use [lg]; glass controls use [pill]. */
object Radius {
    val xs = 8.dp
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 24.dp
    val pill = 999.dp
}

/** Stroke widths. */
object Stroke {
    val hairline = 1.dp
    val strong = 1.5.dp
}

/** Reusable component sizes. All interactive targets are at least 48dp. */
object Sizes {
    val touchTarget = 48.dp
    val iconSm = 16.dp
    val iconMd = 20.dp
    val iconTile = 40.dp
    val ticketMinHeight = 76.dp
    val ticketNotch = 7.dp
    val ticketCorner = 18.dp
}

val ShouzhangShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.sm),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(26.dp)
)
