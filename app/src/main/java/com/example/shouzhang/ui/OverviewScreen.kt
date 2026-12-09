package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AmberSoft
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import java.time.LocalDate

@Composable
fun OverviewScreen(
    uiState: OverviewUiState,
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit,
    onSettings: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSubscriptions: () -> Unit
) {
    val today = remember { LocalDate.now() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 138.dp)
    ) {
        OverviewHeader(
            today = today,
            onAdd = onAdd,
            onToast = onToast,
            onSettings = onSettings
        )

        Spacer(Modifier.height(16.dp))
        SummaryCard(uiState, onOpenTransactions)

        if (uiState.negativeCount > 0) {
            Spacer(Modifier.height(12.dp))
            AlertCard(uiState, onOpenWallet)
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = "随手记", hint = "点一下，记一笔")
        Spacer(Modifier.height(8.dp))
        QuickActions(uiState, onAdd)

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("待扣账单", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.weight(1f))
            val tag = when {
                uiState.tomorrowCount > 0 -> "明天 ${uiState.tomorrowCount} 笔"
                uiState.dueCount > 0 -> "本月 ${uiState.dueCount} 笔"
                else -> "暂无"
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(AmberSoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(tag, fontSize = 9.5.sp, color = Amber)
            }
        }
        Spacer(Modifier.height(8.dp))
        BillsCard(uiState, onOpenSubscriptions)

        Spacer(Modifier.height(18.dp))
        SectionHeader(
            title = "最近记账",
            action = "全部",
            onAction = onOpenTransactions
        )
        Spacer(Modifier.height(8.dp))
        RecentCard(uiState, onAdd, onToast, onTransactionClick)
    }
}

@Composable
private fun OverviewHeader(
    today: LocalDate,
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("${weekdayLabel(today)} · 今天", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${today.monthValue}月${today.dayOfMonth}日",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                letterSpacing = (-0.6f).sp
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundIconButton(
                icon = Icons.Outlined.Tune,
                contentDescription = "设置",
                onClick = onSettings
            )
            RoundIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = "记一笔",
                onClick = onAdd,
                emphasized = true
            )
        }
    }
}

@Composable
private fun SummaryCard(uiState: OverviewUiState, onOpenTransactions: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val expense = uiState.expenseMinor
    val budget = uiState.budgetMinor
    val usedPercent = budgetPercent(expense, budget)
    val remaining = budget - expense
    val fraction = if (budget > 0) {
        (expense.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(SurfaceHigh, Surface)))
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${uiState.monthLabel}支出", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.weight(1f))
            Text(
                text = "明细",
                fontSize = 12.sp,
                color = Blue,
                modifier = Modifier.clickable(onClick = onOpenTransactions)
            )
        }

        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "¥${formatWhole(expense)}",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                letterSpacing = (-1f).sp
            )
            Text(
                text = ".${formatCents(expense)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${uiState.transactionCount} 笔",
                fontSize = 11.5.sp,
                color = Faint,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("收入", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                "+${formatMoney(uiState.incomeMinor)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Positive
            )
            Spacer(Modifier.size(7.dp))
            Dot(Color.White.copy(alpha = 0.2f))
            Spacer(Modifier.size(7.dp))
            Text("结余", fontSize = 11.5.sp, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                formatBalance(uiState.balanceMinor),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        }

        Spacer(Modifier.height(12.dp))
        if (budget > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("预算已用 $usedPercent%", fontSize = 10.5.sp, color = Muted)
                Text(
                    if (remaining >= 0) "还剩 ${formatMoney(remaining)}"
                    else "超支 ${formatMoney(-remaining)}",
                    fontSize = 10.5.sp,
                    color = if (remaining >= 0) Muted else Amber
                )
            }
        } else {
            Text("还未设置预算", fontSize = 10.5.sp, color = Faint)
        }

        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(Color(0xFFE8E8EB))
                )
            }
        }
    }
}

@Composable
private fun AlertCard(uiState: OverviewUiState, onOpenWallet: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AmberSoft)
            .border(1.dp, Amber.copy(alpha = 0.2f), shape)
            .clickable(onClick = onOpenWallet)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Amber.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = Amber,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "${uiState.negativeCount} 个账户有欠款",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFEBC08F)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "欠款 ${formatMoney(uiState.debtTotalMinor)} · 去钱包看看",
                fontSize = 10.5.sp,
                color = Color(0xFFB88E63)
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFA87E55),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun QuickActions(uiState: OverviewUiState, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickAction(
            label = "咖啡",
            amount = quickLabel(uiState.quickAmounts["咖啡"]),
            icon = Icons.Outlined.LocalCafe,
            tint = Amber,
            background = AmberSoft,
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "餐饮",
            amount = quickLabel(uiState.quickAmounts["餐饮"]),
            icon = Icons.Outlined.Restaurant,
            tint = Color(0xFFE08060),
            background = Color(0x24E08060),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "交通",
            amount = quickLabel(uiState.quickAmounts["交通"]),
            icon = Icons.Outlined.DirectionsBus,
            tint = Color(0xFF7FA0E6),
            background = Color(0x247FA0E6),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "购物",
            amount = quickLabel(uiState.quickAmounts["购物"]),
            icon = Icons.Outlined.ShoppingBag,
            tint = Color(0xFFA5A7AE),
            background = Color(0x1AFFFFFF),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
    }
}

@Composable
private fun QuickAction(
    label: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.5.sp, color = Ink)
        Spacer(Modifier.height(1.dp))
        Text(amount, fontSize = 9.5.sp, color = Faint)
    }
}

@Composable
private fun BillsCard(uiState: OverviewUiState, onOpenSubscriptions: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        if (uiState.subscriptions.isEmpty()) {
            Text(
                "暂无待扣账单",
                fontSize = 12.sp,
                color = Faint,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 18.dp)
            )
        } else {
            uiState.subscriptions.forEachIndexed { index, sub ->
                BillRow(sub)
                if (index < uiState.subscriptions.lastIndex) {
                    HorizontalDivider(color = LineSoft, thickness = 1.dp)
                }
            }
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSubscriptions)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("本月还要扣 ", fontSize = 11.sp, color = Muted)
                Text(
                    formatMoney(uiState.dueTotalMinor),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFB4B8C0),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun BillRow(sub: SubscriptionEntity) {
    val (icon, tint, background) = subscriptionVisual(sub.name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTile(icon = icon, tint = tint, background = background)
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(sub.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(dueLabel(sub.nextDueEpochDay), fontSize = 10.5.sp, color = Faint)
        }
        Text(
            formatMoney(sub.amountMinor),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Ink
        )
    }
}

private fun subscriptionVisual(name: String): Triple<ImageVector, Color, Color> = when {
    name.contains("Claude", ignoreCase = true) ->
        Triple(Icons.Outlined.AutoAwesome, Color(0xFFE08060), Color(0x24E08060))

    name.contains("Telegram", ignoreCase = true) ->
        Triple(Icons.AutoMirrored.Outlined.Send, Color(0xFF69AEE0), Color(0x2469AEE0))

    else ->
        Triple(Icons.Outlined.ReceiptLong, Color(0xFFA5A7AE), Color(0x14FFFFFF))
}

@Composable
private fun RecentCard(
    uiState: OverviewUiState,
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    if (uiState.recent.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Surface)
                .border(1.dp, Line, shape)
                .clickable(onClick = onAdd)
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("还没有记账", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text("点这里或右上角 + 记第一笔", fontSize = 11.sp, color = Faint)
        }
        return
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        uiState.recent.forEachIndexed { index, item ->
            TransactionRow(item) { onTransactionClick(item) }
            if (index < uiState.recent.lastIndex) {
                HorizontalDivider(color = LineSoft, thickness = 1.dp)
            }
        }
    }
}

@Composable
private fun TransactionRow(
    item: TransactionWithDetails,
    onClick: () -> Unit
) {
    val tx = item.transaction
    val title = tx.note.ifBlank { item.categoryName ?: "未分类" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TransactionIcon(
            note = tx.note,
            categoryName = item.categoryName,
            colorHex = item.categoryColor
        )
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(
                "${transactionTimeLabel(tx.occurredAt)} · ${item.accountName ?: "未选账户"}",
                fontSize = 10.5.sp,
                color = Faint
            )
        }
        Text(
            formatSignedMoney(tx.amountMinor, tx.type == "EXPENSE"),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (tx.type == "EXPENSE") Ink else Positive
        )
    }
}
private fun quickLabel(amountMinor: Long?): String =
    if (amountMinor != null && amountMinor > 0) formatMoney(amountMinor) else "记一笔"