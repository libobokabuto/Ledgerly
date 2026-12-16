package com.example.shouzhang.ui.theme

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * Ticket outline: rounded corners plus two semicircular notches on the sides at the
 * perforation line. Horizontal tickets cut along X (amount panel on the right);
 * vertical tickets cut along Y (amount panel at the bottom).
 */
class TicketShape(
    private val cutFraction: Float = 0.66f,
    private val vertical: Boolean = false,
    private val notchRadius: Dp = Sizes.ticketNotch,
    private val cornerRadius: Dp = Sizes.ticketCorner
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val notch = with(density) { notchRadius.toPx() }
        val corner = with(density) { cornerRadius.toPx() }
        val path = Path()
        if (!vertical) {
            val x = (size.width * cutFraction).coerceIn(corner + notch, size.width - corner - notch)
            path.moveTo(corner, 0f)
            path.lineTo(x - notch, 0f)
            path.arcTo(Rect(x - notch, -notch, x + notch, notch), 180f, -180f, false)
            path.lineTo(size.width - corner, 0f)
            path.arcTo(Rect(size.width - 2 * corner, 0f, size.width, 2 * corner), 270f, 90f, false)
            path.lineTo(size.width, size.height - corner)
            path.arcTo(
                Rect(size.width - 2 * corner, size.height - 2 * corner, size.width, size.height),
                0f,
                90f,
                false
            )
            path.lineTo(x + notch, size.height)
            path.arcTo(
                Rect(x - notch, size.height - notch, x + notch, size.height + notch),
                0f,
                -180f,
                false
            )
            path.lineTo(corner, size.height)
            path.arcTo(Rect(0f, size.height - 2 * corner, 2 * corner, size.height), 90f, 90f, false)
            path.lineTo(0f, corner)
            path.arcTo(Rect(0f, 0f, 2 * corner, 2 * corner), 180f, 90f, false)
            path.close()
        } else {
            val y = (size.height * cutFraction).coerceIn(corner + notch, size.height - corner - notch)
            path.moveTo(corner, 0f)
            path.lineTo(size.width - corner, 0f)
            path.arcTo(Rect(size.width - 2 * corner, 0f, size.width, 2 * corner), 270f, 90f, false)
            path.lineTo(size.width, y - notch)
            path.arcTo(
                Rect(size.width - notch, y - notch, size.width + notch, y + notch),
                270f,
                -180f,
                false
            )
            path.lineTo(size.width, size.height - corner)
            path.arcTo(
                Rect(size.width - 2 * corner, size.height - 2 * corner, size.width, size.height),
                0f,
                90f,
                false
            )
            path.lineTo(corner, size.height)
            path.arcTo(Rect(0f, size.height - 2 * corner, 2 * corner, size.height), 90f, 90f, false)
            path.lineTo(0f, y + notch)
            path.arcTo(Rect(-notch, y - notch, notch, y + notch), 90f, -180f, false)
            path.lineTo(0f, corner)
            path.arcTo(Rect(0f, 0f, 2 * corner, 2 * corner), 180f, 90f, false)
            path.close()
        }
        return Outline.Generic(path)
    }
}
