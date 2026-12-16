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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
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
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AmberSoft
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import com.example.shouzhang.ui.theme.categoryAccent
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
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
            Text("待扣账单", style = AppType.SectionTitle, color = Ink)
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
                Text(tag, style = AppType.Micro, color = Amber)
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
        Spacer(Modifier.height(4.dp))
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
            Text("${uiState.monthLabel}支出", style = AppType.Caption, color = Muted)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(onClick = onOpenTransactions),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = "明细",
                    style = AppType.Label,
                    color = Blue
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "¥${formatWhole(expense)}",
                style = AppType.AmountHero,
                color = Ink
            )
            Text(
                text = ".${formatCents(expense)}",
                style = AppType.AmountHeroFraction,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${uiState.transactionCount} 笔",
                style = AppType.Caption,
                color = Faint,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("收入", style = AppType.Caption, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                "+${formatMoney(uiState.incomeMinor)}",
                style = AppType.AmountTiny,
                color = Positive
            )
            Spacer(Modifier.size(7.dp))
            Dot(Color.White.copy(alpha = 0.2f))
            Spacer(Modifier.size(7.dp))
            Text("结余", style = AppType.Caption, color = Muted)
            Spacer(Modifier.size(4.dp))
            Text(
                formatBalance(uiState.balanceMinor),
                style = AppType.AmountTiny,
                color = Ink
            )
        }

        Spacer(Modifier.height(12.dp))
        if (budget > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("预算已用 $usedPercent%", style = AppType.Micro, color = Muted)
                Text(
                    if (remaining >= 0) "还剩 ${formatMoney(remaining)}"
                    else "超支 ${formatMoney(-remaining)}",
                    style = AppType.Micro,
                    color = if (remaining >= 0) Muted else Amber
                )
            }
        } else {
            Text("还未设置预算", style = AppType.Micro, color = Faint)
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
            tint = categoryAccent(null, "咖啡"),
            background = categoryAccent(null, "咖啡").copy(alpha = 0.20f),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "餐饮",
            amount = quickLabel(uiState.quickAmounts["餐饮"]),
            icon = Icons.Outlined.Restaurant,
            tint = categoryAccent(null, "餐饮"),
            background = categoryAccent(null, "餐饮").copy(alpha = 0.20f),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "交通",
            amount = quickLabel(uiState.quickAmounts["交通"]),
            icon = Icons.Outlined.DirectionsBus,
            tint = categoryAccent(null, "交通"),
            background = categoryAccent(null, "交通").copy(alpha = 0.20f),
            modifier = Modifier.weight(1f),
            onClick = onAdd
        )
        QuickAction(
            label = "购物",
            amount = quickLabel(uiState.quickAmounts["购物"]),
            icon = Icons.Outlined.ShoppingBag,
            tint = categoryAccent(null, "购物"),
            background = categoryAccent(null, "购物").copy(alpha = 0.20f),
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
        Text(label, style = AppType.Caption, color = Ink)
        Spacer(Modifier.height(1.dp))
        Text(
            amount,
            style = if (amount.startsWith("¥")) AppType.AmountTiny else AppType.Micro,
            color = Faint
        )
    }
}

@Composable
private fun BillsCard(uiState: OverviewUiState, onOpenSubscriptions: () -> Unit) {
    if (uiState.subscriptions.isEmpty()) {
        val shape = RoundedCornerShape(Radius.lg)
        Text(
            "暂无待扣账单",
            style = AppType.Body,
            color = Faint,
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Surface)
                .border(1.dp, Line, shape)
                .padding(horizontal = 14.dp, vertical = 18.dp)
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        uiState.subscriptions.forEach { sub ->
            SubscriptionTicket(
                name = sub.name,
                amountMinor = sub.amountMinor,
                subtitle = dueLabel(sub.nextDueEpochDay),
                caption = "待扣",
                onClick = onOpenSubscriptions
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onOpenSubscriptions)
                .padding(horizontal = Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("本月还要扣 ", style = AppType.Caption, color = Muted)
            Text(
                formatMoney(uiState.dueTotalMinor),
                style = AppType.AmountTiny,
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
            Text("还没有记账", style = AppType.SectionTitle, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text("点这里或右上角 + 记第一笔", style = AppType.Caption, color = Faint)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        uiState.recent.forEach { item ->
            TransactionTicket(item) { onTransactionClick(item) }
        }
    }
}
private fun quickLabel(amountMinor: Long?): String =
    if (amountMinor != null && amountMinor > 0) formatMoney(amountMinor) else "记一笔"
