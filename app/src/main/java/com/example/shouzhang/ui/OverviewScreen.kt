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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Payments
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AmberSoft
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.BlueSoft
import com.example.shouzhang.ui.theme.CategoryTeal
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import com.example.shouzhang.ui.theme.brandAccent
import com.example.shouzhang.ui.theme.categoryAccent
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
    onOpenSubscriptions: () -> Unit,
    onOpenBudget: () -> Unit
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

        Spacer(Modifier.height(12.dp))
        SectionHeader(
            title = "下一笔待扣",
            action = "周期账单",
            onAction = onOpenSubscriptions
        )
        NextDueHero(
            next = uiState.nextSubscription,
            dueDaysNext7 = uiState.dueDaysNext7,
            today = today,
            onOpenSubscriptions = onOpenSubscriptions
        )

        Spacer(Modifier.height(16.dp))
        SummaryCard(uiState, onOpenTransactions, onOpenBudget)

        if (uiState.negativeCount > 0) {
            Spacer(Modifier.height(12.dp))
            AlertCard(uiState, onOpenWallet)
        }

        Spacer(Modifier.height(16.dp))
        WeekChartCard(uiState, today)

        Spacer(Modifier.height(12.dp))
        InfoCard(uiState, onOpenWallet, onOpenSubscriptions)

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = "本地洞察", hint = "只用本地数据")
        Spacer(Modifier.height(4.dp))
        InsightsCard(uiState)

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
private fun NextDueHero(
    next: SubscriptionEntity?,
    dueDaysNext7: Set<Long>,
    today: LocalDate,
    onOpenSubscriptions: () -> Unit
) {
    if (next == null) {
        EmptyNextDueCard(onOpenSubscriptions)
        return
    }
    val accent = brandAccent(next.name)
    val layerShape = RoundedCornerShape(Radius.lg)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.60f)
                .height(150.dp)
                .rotate(-6f)
                .offset(y = 16.dp)
                .clip(layerShape)
                .background(lerp(SurfaceHigh, accent, 0.18f))
                .border(1.dp, Line, layerShape)
        )
        Box(
            Modifier
                .fillMaxWidth(0.64f)
                .height(150.dp)
                .rotate(5f)
                .offset(y = 10.dp)
                .clip(layerShape)
                .background(lerp(SurfaceHigh, accent, 0.11f))
                .border(1.dp, Line, layerShape)
        )
        Box(Modifier.fillMaxWidth(0.70f)) {
            TicketCard(
                orientation = TicketOrientation.Vertical,
                tint = accent,
                cutFraction = 0.58f,
                onClick = onOpenSubscriptions,
                main = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MerchantIcon(
                            name = next.name,
                            packageName = subscriptionPackage(next.name),
                            size = 44.dp,
                            preferBrandLetter = true
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = next.name,
                            style = AppType.CardTitle,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${dueLabel(next.nextDueEpochDay, today)} · ${cycleLabel(next.cycle)}",
                            style = AppType.Caption,
                            color = Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                amount = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatMoney(next.amountMinor),
                            style = AppType.AmountLarge,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "待扣",
                            style = AppType.Micro,
                            color = Muted
                        )
                    }
                }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    SevenDayScale(today = today, dueDays = dueDaysNext7)
}

@Composable
private fun EmptyNextDueCard(onOpenSubscriptions: () -> Unit) {
    val shape = RoundedCornerShape(Radius.lg)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .clickable(onClick = onOpenSubscriptions)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(BlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = Blue,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("还没有周期账单", style = AppType.BodyStrong, color = Ink)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "添加订阅、房租或话费，这里会显示下一笔待扣和未来 7 天刻度",
            style = AppType.Caption,
            color = Faint,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.touchTarget)
                .clip(RoundedCornerShape(22.dp))
                .background(BlueSoft)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = Blue,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text("去创建", style = AppType.Label, color = Blue)
        }
    }
}

@Composable
private fun SevenDayScale(today: LocalDate, dueDays: Set<Long>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (offset in 0L..6L) {
            val date = today.plusDays(offset)
            val isToday = offset == 0L
            val hasDue = date.toEpochDay() in dueDays
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(if (hasDue || isToday) 12.dp else 8.dp)
                        .background(
                            when {
                                hasDue -> Blue
                                isToday -> Ink.copy(alpha = 0.5f)
                                else -> Line
                            }
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isToday) "今天" else weekdayLabel(date).removePrefix("周"),
                    style = AppType.Micro,
                    color = if (isToday) Ink else Muted
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "${date.dayOfMonth}",
                    style = AppType.AmountTiny,
                    color = if (isToday) Ink else Faint
                )
                Spacer(Modifier.height(3.dp))
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (hasDue) Blue else Color.Transparent)
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    uiState: OverviewUiState,
    onOpenTransactions: () -> Unit,
    onOpenBudget: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val expense = uiState.expenseMinor
    val budget = uiState.budgetMinor
    val remaining = uiState.budgetRemainingMinor
    val overBudget = budget > 0 && remaining < 0
    val spentFraction = if (budget > 0) {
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

        Spacer(Modifier.height(14.dp))
        if (budget > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "已花 ${formatMoney(expense)}",
                    style = AppType.Micro,
                    color = Muted
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (overBudget) "超支 ${formatMoney(-remaining)}"
                    else "预算还剩 ${formatMoney(remaining)}",
                    style = AppType.Micro,
                    color = if (overBudget) Amber else Muted
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (spentFraction > 0f) {
                    Box(
                        Modifier
                            .weight(spentFraction)
                            .fillMaxHeight()
                            .background(if (overBudget) Amber else Blue)
                    )
                }
                if (spentFraction < 1f) {
                    Box(
                        Modifier
                            .weight(1f - spentFraction)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.08f))
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "每天可花 ${formatMoney(uiState.dailySpendableMinor)}",
                    style = AppType.Micro,
                    color = Ink
                )
                Text(
                    text = "已用 ${budgetPercent(expense, budget)}% · 剩 ${uiState.daysLeftInMonth} 天",
                    style = AppType.Micro,
                    color = Faint
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.touchTarget)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Color.White.copy(alpha = 0.04f))
                    .clickable(onClick = onOpenBudget)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("还没设置本月预算", style = AppType.Caption, color = Muted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "设置后可看预算还剩多少、每天可花多少",
                        style = AppType.Micro,
                        color = Faint
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("去设置", style = AppType.Label, color = Blue)
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = Blue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun WeekChartCard(uiState: OverviewUiState, today: LocalDate) {
    val shape = RoundedCornerShape(Radius.lg)
    val weekDays = uiState.weekDays
    val weekTotal = uiState.weekTotalMinor
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("本周支出", style = AppType.Caption, color = Muted)
            Spacer(Modifier.weight(1f))
            Text(
                text = if (weekTotal == 0L) "本周还没有支出" else formatMoney(weekTotal),
                style = if (weekTotal == 0L) AppType.Micro else AppType.AmountTiny,
                color = if (weekTotal == 0L) Faint else Ink
            )
        }
        Spacer(Modifier.height(10.dp))
        val maxAmount = weekDays.maxOfOrNull { it.amountMinor }?.coerceAtLeast(1L) ?: 1L
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weekDays.forEach { day ->
                val isToday = day.date == today
                val fraction = if (day.amountMinor <= 0L) {
                    0f
                } else {
                    (day.amountMinor.toFloat() / maxAmount.toFloat()).coerceAtLeast(0.10f)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (day.amountMinor > 0L) {
                            Box(
                                Modifier
                                    .fillMaxWidth(0.52f)
                                    .fillMaxHeight(fraction)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 6.dp,
                                            topEnd = 6.dp
                                        )
                                    )
                                    .background(
                                        if (isToday) Blue else Color.White.copy(alpha = 0.22f)
                                    )
                            )
                        } else {
                            Box(
                                Modifier
                                    .fillMaxWidth(0.52f)
                                    .height(2.dp)
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = weekdayLabel(day.date).removePrefix("周"),
                        style = AppType.Micro,
                        color = if (isToday) Blue else Muted
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = "${day.date.dayOfMonth}",
                        style = AppType.Micro,
                        color = if (isToday) Ink else Faint
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    uiState: OverviewUiState,
    onOpenWallet: () -> Unit,
    onOpenSubscriptions: () -> Unit
) {
    val shape = RoundedCornerShape(Radius.lg)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoCell(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenWallet)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            label = "净资产",
            value = formatBalance(uiState.netAssetsMinor),
            caption = "${uiState.accountCount} 个本地账户余额合计"
        )
        Box(
            Modifier
                .width(1.dp)
                .height(46.dp)
                .background(LineSoft)
        )
        InfoCell(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenSubscriptions)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            label = "本月剩余待扣",
            value = formatMoney(uiState.upcomingTotalMinor),
            caption = "${uiState.upcomingSubCount} 笔周期账单 · 今天至月底"
        )
    }
}

@Composable
private fun InfoCell(
    modifier: Modifier,
    label: String,
    value: String,
    caption: String
) {
    Column(modifier) {
        Text(label, style = AppType.Micro, color = Muted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = AppType.AmountMedium,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = caption,
            style = AppType.Micro,
            color = Faint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InsightsCard(uiState: OverviewUiState) {
    val shape = RoundedCornerShape(Radius.lg)
    // Built during composition so hiding amounts also hides values in insight text.
    val insights = buildOverviewInsights(
        budgetMinor = uiState.budgetMinor,
        monthExpenseMinor = uiState.expenseMinor,
        monthToDateExpenseMinor = uiState.monthToDateExpenseMinor,
        previousMonthSamePeriodMinor = uiState.previousMonthSamePeriodMinor,
        daysLeft = uiState.daysLeftInMonth,
        upcomingSubCount = uiState.upcomingSubCount,
        upcomingSubTotalMinor = uiState.upcomingTotalMinor,
        money = ::formatMoney
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
    ) {
        if (insights.isEmpty()) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 16.dp)) {
                Text("还没有足够的本地数据", style = AppType.Body, color = Muted)
                Spacer(Modifier.height(3.dp))
                Text(
                    "记几笔、设置预算或添加周期账单后，这里会出现统计",
                    style = AppType.Caption,
                    color = Faint
                )
            }
        } else {
            insights.forEachIndexed { index, insight ->
                if (index > 0) {
                    HorizontalDivider(
                        color = LineSoft,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
                InsightRow(insight)
            }
        }
    }
}

@Composable
private fun InsightRow(insight: OverviewInsight) {
    val icon: ImageVector
    val tint: Color
    when (insight.tone) {
        InsightTone.Budget -> {
            icon = Icons.Outlined.Payments
            tint = Blue
        }
        InsightTone.Comparison -> {
            icon = Icons.AutoMirrored.Outlined.TrendingUp
            tint = CategoryTeal
        }
        InsightTone.Fixed -> {
            icon = Icons.Outlined.CalendarMonth
            tint = Amber
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = insight.title,
                style = AppType.BodyStrong,
                color = Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = insight.body,
                style = AppType.Caption,
                color = Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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
            Text("本月剩余待扣 ", style = AppType.Caption, color = Muted)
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

private fun cycleLabel(cycle: String): String = when (cycle) {
    "YEARLY" -> "每年"
    "WEEKLY" -> "每周"
    else -> "每月"
}
