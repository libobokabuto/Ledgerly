package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Stroke
import kotlin.math.pow

private val CardInk = Color(0xFFF7F8FB)
private val CardInkSecondary = Color(0xFFE4E7EF)
private val CardDebtInk = Color(0xFFFFD8D0)
private val DebtBadgeBackground = Color(0xFFF2C0B6)
private val DebtBadgeInk = Color(0xFF311311)

/** White text stays readable on every account brand colour. */
private const val MaxCardLuminance = 0.09f

private fun RelativeLuminance(color: Color): Float {
    fun linear(channel: Float): Float =
        if (channel <= 0.03928f) channel / 12.92f
        else ((channel + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * linear(color.red) +
        0.7152f * linear(color.green) +
        0.0722f * linear(color.blue)
}

/**
 * Turns the account's stored colour into a deep brand tone that still reads as the
 * user's chosen colour, but keeps white text at a comfortable contrast ratio.
 */
fun accountBrandBase(account: AccountEntity): Color {
    val raw = colorFromHex(account.colorHex)
    if (RelativeLuminance(raw) <= MaxCardLuminance) return raw
    val dark = Color(0xFF0C0C10)
    var low = 0f
    var high = 1f
    repeat(12) {
        val mid = (low + high) / 2f
        if (RelativeLuminance(lerp(raw, dark, mid)) <= MaxCardLuminance) {
            high = mid
        } else {
            low = mid
        }
    }
    return lerp(raw, dark, high)
}

private fun Modifier.brandCard(
    account: AccountEntity,
    shape: RoundedCornerShape
): Modifier = this
    .clip(shape)
    .drawBehind {
        val base = accountBrandBase(account)
        val top = lerp(base, Color.White, 0.06f)
        val bottom = lerp(base, Color.Black, 0.42f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(top, base, bottom),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        // Soft brand light in the top-right corner, like light across a bank card.
        val glowCenter = Offset(size.width * 0.86f, size.height * 0.06f)
        val glowRadius = size.width * 0.56f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                center = glowCenter,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = glowCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.03f),
            radius = size.width * 0.26f,
            center = Offset(size.width * 0.80f, size.height * 1.05f)
        )
    }
    .border(Stroke.hairline, Color.White.copy(alpha = 0.14f), shape)

@Composable
private fun DebtBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(DebtBadgeBackground)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "欠款",
            style = AppType.Micro.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = DebtBadgeInk
        )
    }
}

@Composable
private fun AccountIconTile(account: AccountEntity, size: Int = 46) {
    val tileShape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(tileShape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(Stroke.hairline, Color.White.copy(alpha = 0.18f), tileShape),
        contentAlignment = Alignment.Center
    ) {
        AccountAppIcon(account, size = (size - 10).dp)
    }
}

@Composable
private fun WalletBalanceBlock(account: AccountEntity) {
    val negative = account.balanceMinor < 0
    Text(
        text = formatBalance(account.balanceMinor),
        style = AppType.AmountMedium,
        color = if (negative) CardDebtInk else CardInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Bank-card style account card used in the wallet stack.
 * The bottom [WalletCardOverlap] is reserved for the next card to overlap.
 */
@Composable
fun WalletAccountCard(
    account: AccountEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Radius.lg)
    val negative = account.balanceMinor < 0
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WalletCardHeight)
            .brandCard(account, shape)
            .clickable(onClick = onClick)
            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = WalletCardOverlap + Spacing.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountIconTile(account)
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = AppType.CardTitle,
                color = CardInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${accountTypeLabel(account.type)} · ${account.currency}",
                    style = AppType.Caption,
                    color = CardInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (negative) {
                    Spacer(Modifier.width(6.dp))
                    DebtBadge()
                }
            }
        }
        Spacer(Modifier.width(Spacing.sm))
        WalletBalanceBlock(account)
    }
}

val WalletCardHeight = 118.dp
val WalletCardOverlap = 18.dp

/** Larger version of the same brand card used at the top of account details. */
@Composable
fun AccountDetailCard(
    account: AccountEntity,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Radius.xl)
    val negative = account.balanceMinor < 0
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .brandCard(account, shape)
            .padding(Spacing.lg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccountIconTile(account, size = 48)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = AppType.CardTitle,
                    color = CardInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${accountTypeLabel(account.type)} · ${account.currency}",
                    style = AppType.Caption,
                    color = CardInkSecondary,
                    maxLines = 1
                )
            }
            if (negative) DebtBadge()
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = if (negative) "当前欠款" else "当前余额",
            style = AppType.Label,
            color = CardInkSecondary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = formatBalance(account.balanceMinor),
            style = AppType.AmountHero,
            color = if (negative) CardDebtInk else CardInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
