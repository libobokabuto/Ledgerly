package com.example.shouzhang.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Very faint ambient gradient behind the top of a screen. Disabled in OLED pure-black
 * mode so true black pixels stay black.
 */
@Composable
fun AmbientGradient(
    modifier: Modifier = Modifier,
    height: Dp = 380.dp
) {
    if (ThemeState.oledBlack) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Blue.copy(alpha = 0.10f),
                        0.5f to Blue.copy(alpha = 0.035f),
                        1f to Color.Transparent
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(CategoryClay.copy(alpha = 0.055f), Color.Transparent),
                        center = Offset(size.width * 0.88f, 0f),
                        radius = size.width * 0.8f
                    )
                )
            }
    )
}
