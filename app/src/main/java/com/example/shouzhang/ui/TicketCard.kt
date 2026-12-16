package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.data.local.TransferEntity
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.ExpenseColor
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.IncomeColor
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Stroke
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.TicketShape
import com.example.shouzhang.ui.theme.brandAccent
import com.example.shouzhang.ui.theme.categoryAccent
import java.time.Instant
import java.time.ZoneId

enum class TicketOrientation { Horizontal, Vertical }

/**
 * Ticket card with rounded corners, two side notches, a perforation line and a
 * low-saturation tinted amount panel, in horizontal and vertical layouts.
 */
@Composable
fun TicketCard(
    modifier: Modifier = Modifier,
    orientation: TicketOrientation = TicketOrientation.Horizontal,
    tint: Color,
    cutFraction: Float = if (orientation == TicketOrientation.Horizontal) 0.66f else 0.62f,
    onClick: (() -> Unit)? = null,
    main: @Composable () -> Unit,
    amount: @Composable () -> Unit
) {
    val base = Surface
    val borderColor = Line
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    if (orientation == TicketOrientation.Horizontal) {
        val shape = remember(cutFraction) {
            TicketShape(
                cutFraction = cutFraction,
                vertical = false,
                notchRadius = Sizes.ticketNotch,
                cornerRadius = Sizes.ticketCorner
            )
        }
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .drawBehind {
                    drawTicketSurface(
                        shape = shape,
                        base = base,
                        tint = tint,
                        orientation = TicketOrientation.Horizontal,
                        cutFraction = cutFraction
                    )
                }
                .border(Stroke.hairline, borderColor, shape)
                .then(clickModifier)
        ) {
            val amountWidth = maxWidth * (1f - cutFraction)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.ticketMinHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) { main() }
                Box(Modifier.width(amountWidth)) { amount() }
            }
        }
    } else {
        var mainHeight by remember { mutableIntStateOf(0) }
        var totalHeight by remember { mutableIntStateOf(0) }
        val effectiveCut = if (mainHeight > 0 && totalHeight > 0) {
            (mainHeight.toFloat() / totalHeight.toFloat()).coerceIn(0.2f, 0.88f)
        } else {
            cutFraction
        }
        val shape = remember(effectiveCut) {
            TicketShape(
                cutFraction = effectiveCut,
                vertical = true,
                notchRadius = Sizes.ticketNotch,
                cornerRadius = Sizes.ticketCorner
            )
        }
        Box(
            modifier = modifier
                .fillMaxWidth()
                .onSizeChanged { totalHeight = it.height }
                .clip(shape)
                .drawBehind {
                    drawTicketSurface(
                        shape = shape,
                        base = base,
                        tint = tint,
                        orientation = TicketOrientation.Vertical,
                        cutFraction = effectiveCut
                    )
                }
                .border(Stroke.hairline, borderColor, shape)
                .then(clickModifier)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { mainHeight = it.height }
                ) {
                    main()
                }
                Box(Modifier.fillMaxWidth()) { amount() }
            }
        }
    }
}

private fun DrawScope.drawTicketSurface(
    shape: TicketShape,
    base: Color,
    tint: Color,
    orientation: TicketOrientation,
    cutFraction: Float
) {
    val outline = shape.createOutline(size, layoutDirection, this)
    val outlinePath = (outline as Outline.Generic).path
    clipPath(outlinePath) {
        drawRect(color = base)
        if (orientation == TicketOrientation.Horizontal) {
            val x = size.width * cutFraction
            drawRect(
                color = tint.copy(alpha = 0.20f),
                topLeft = Offset(x, 0f),
                size = Size(size.width - x, size.height)
            )
        } else {
            val y = size.height * cutFraction
            drawRect(
                color = tint.copy(alpha = 0.20f),
                topLeft = Offset(0f, y),
                size = Size(size.width, size.height - y)
            )
        }
    }
    val notch = Sizes.ticketNotch.toPx()
    val perforation = Color.White.copy(alpha = 0.16f)
    val dash = PathEffect.dashPathEffect(
        intervals = floatArrayOf(3.dp.toPx(), 3.dp.toPx()),
        phase = 0f
    )
    if (orientation == TicketOrientation.Horizontal) {
        val x = size.width * cutFraction
        drawLine(
            color = perforation,
            start = Offset(x, notch),
            end = Offset(x, size.height - notch),
            strokeWidth = Stroke.hairline.toPx(),
            pathEffect = dash
        )
    } else {
        val y = size.height * cutFraction
        drawLine(
            color = perforation,
            start = Offset(notch, y),
            end = Offset(size.width - notch, y),
            strokeWidth = Stroke.hairline.toPx(),
            pathEffect = dash
        )
    }
}

@Composable
fun TransactionTicket(
    item: TransactionWithDetails,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tx = item.transaction
    val isExpense = tx.type == "EXPENSE"
    val title = tx.note.ifBlank { item.categoryName ?: "未分类" }
    val accent = categoryAccent(item.categoryColor, item.categoryName)
    TicketCard(
        modifier = modifier,
        orientation = TicketOrientation.Horizontal,
        tint = accent,
        cutFraction = 0.66f,
        onClick = onClick,
        main = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.md, end = Spacing.xs, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MerchantIcon(
                    name = tx.note,
                    merchant = tx.merchant,
                    categoryName = item.categoryName,
                    colorHex = item.categoryColor,
                    size = Sizes.iconTile
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = AppType.CardTitle,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${transactionTimeLabel(tx.occurredAt)} · ${item.accountName ?: "未选账户"}",
                        style = AppType.Caption,
                        color = Faint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        amount = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs, vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatSignedMoney(tx.amountMinor, isExpense),
                    style = AppType.AmountSmall,
                    color = if (isExpense) ExpenseColor else IncomeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.categoryName ?: "未分类",
                    style = AppType.Micro,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

@Composable
fun SubscriptionTicket(
    name: String,
    amountMinor: Long,
    subtitle: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryName: String? = null,
    iconPackage: String? = subscriptionPackage(name),
    onDelete: (() -> Unit)? = null
) {
    val accent = brandAccent(name)
    TicketCard(
        modifier = modifier,
        orientation = TicketOrientation.Horizontal,
        tint = accent,
        cutFraction = 0.66f,
        onClick = onClick,
        main = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.md, end = Spacing.xs, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MerchantIcon(
                    name = name,
                    categoryName = categoryName,
                    packageName = iconPackage,
                    size = Sizes.iconTile,
                    preferBrandLetter = true
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = AppType.CardTitle,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = AppType.Caption,
                        color = Faint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onDelete != null) {
                    Box(
                        modifier = Modifier
                            .size(Sizes.touchTarget)
                            .clip(CircleShape)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "删除",
                            tint = Faint,
                            modifier = Modifier.size(Sizes.iconSm)
                        )
                    }
                }
            }
        },
        amount = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs, vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatMoney(amountMinor),
                    style = AppType.AmountSmall,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = caption,
                    style = AppType.Micro,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

@Composable
fun TransferTicket(
    transfer: TransferEntity,
    accountId: Long,
    accounts: List<AccountEntity>,
    modifier: Modifier = Modifier
) {
    val isOut = transfer.fromAccountId == accountId
    val otherId = if (isOut) transfer.toAccountId else transfer.fromAccountId
    val other = accounts.firstOrNull { it.id == otherId }
    val accent = brandAccent(other?.name ?: "转账", other?.colorHex)
    val zone = remember { ZoneId.systemDefault() }
    val date = remember(transfer.occurredAt) {
        Instant.ofEpochMilli(transfer.occurredAt).atZone(zone).toLocalDate()
    }
    TicketCard(
        modifier = modifier,
        orientation = TicketOrientation.Horizontal,
        tint = accent,
        cutFraction = 0.66f,
        main = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.md, end = Spacing.xs, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTile(
                    icon = Icons.Outlined.SwapHoriz,
                    tint = accent,
                    background = accent.copy(alpha = 0.20f),
                    size = Sizes.iconTile
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isOut) {
                            "转出到 ${other?.name ?: "账户"}"
                        } else {
                            "转入自 ${other?.name ?: "账户"}"
                        },
                        style = AppType.CardTitle,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append("${date.monthValue}月${date.dayOfMonth}日")
                            if (transfer.note.isNotBlank()) append(" · ${transfer.note}")
                        },
                        style = AppType.Caption,
                        color = Faint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        amount = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs, vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = (if (isOut) "-" else "+") + formatMoney(transfer.amountMinor),
                    style = AppType.AmountSmall,
                    color = if (isOut) Ink else IncomeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "转账",
                    style = AppType.Micro,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}
