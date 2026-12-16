package com.example.shouzhang.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.CategoryTeal
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import com.example.shouzhang.ui.theme.categoryAccent
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ReportScreen(
    onToast: (String) -> Unit,
    onOpenBudget: () -> Unit = {},
    viewModel: ReportViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 138.dp)
    ) {
        ReportHeader(state, onMode = viewModel::setMode)
        Spacer(Modifier.height(8.dp))
        PeriodNavigator(
            title = state.title,
            onPrevious = viewModel::previous,
            onNext = viewModel::next
        )
        Spacer(Modifier.height(10.dp))
        SummaryCard(state)

        if (state.mode == ReportMode.Month) {
            Spacer(Modifier.height(12.dp))
            BudgetCard(state, onOpenBudget)
        }

        Spacer(Modifier.height(12.dp))
        TrendCard(state)

        Spacer(Modifier.height(12.dp))
        CategoryCard(state)

        Spacer(Modifier.height(12.dp))
        MerchantCard(state)

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = "本地洞察", hint = "只用本地数据")
        Spacer(Modifier.height(4.dp))
        InsightsCard(state)
    }
}

@Composable
private fun ReportHeader(state: ReportUiState, onMode: (ReportMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("${state.year}年", style = AppType.Caption, color = Muted)
            Spacer(Modifier.height(2.dp))
            Text(
                text = "报告",
                style = AppType.ScreenTitleLarge,
                color = Ink
            )
        }
        SegControl(state.mode, onMode)
    }
}

@Composable
private fun SegControl(selected: ReportMode, onChange: (ReportMode) -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.055f))
            .padding(3.dp)
    ) {
        ReportMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val background = animateColorAsState(
                targetValue = if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                animationSpec = tween(140),
                label = "reportModeBg"
            ).value
            val textColor = animateColorAsState(
                targetValue = if (isSelected) Ink else Muted,
                animationSpec = tween(140),
                label = "reportModeText"
            ).value
            Box(
                Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(background)
                    .pressable(onClick = { onChange(mode) }),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (mode == ReportMode.Month) "月" else "年",
                    style = AppType.Label,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun PeriodNavigator(
    title: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onPrevious),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = UiIcons.ChevronLeft,
                contentDescription = "上一个周期",
                tint = Muted,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = title,
            style = AppType.CardTitle,
            color = Ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onNext),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = UiIcons.ChevronRight,
                contentDescription = "下一个周期",
                tint = Muted,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ReportCard(
    modifier: Modifier = Modifier,
    gradient: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(Radius.lg)
    val background = if (gradient) {
        Brush.verticalGradient(listOf(SurfaceHigh, Surface))
    } else {
        Brush.verticalGradient(listOf(Surface, Surface))
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, Line, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
private fun SummaryCard(state: ReportUiState) {
    ReportCard(gradient = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${state.title}支出", style = AppType.Caption, color = Muted)
            Spacer(Modifier.weight(1f))
            Text("${state.transactionCount} 笔", style = AppType.Caption, color = Faint)
        }

        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "¥${formatWhole(state.expenseMinor)}",
                style = AppType.AmountHero,
                color = Ink
            )
            Text(
                text = ".${formatCents(state.expenseMinor)}",
                style = AppType.AmountHeroFraction,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        state.comparison?.let { comparison ->
            ExpenseComparisonRow(comparison)
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = LineSoft, thickness = 1.dp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryStat(
                label = "收入",
                value = formatMoney(state.incomeMinor),
                color = Positive,
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                label = "结余",
                value = formatBalance(state.balanceMinor),
                color = Ink,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${if (state.mode == ReportMode.Month) "日均支出" else "月均支出"} " +
                formatMoney(state.averageMinor),
            style = AppType.Caption,
            color = Faint
        )
    }
}

@Composable
private fun ExpenseComparisonRow(comparison: ExpenseComparison) {
    val delta = comparison.currentMinor - comparison.previousMinor
    val percent = samePeriodChangePercent(comparison.currentMinor, comparison.previousMinor)
    val color = when {
        delta < 0L -> Positive
        delta > 0L -> Amber
        else -> Muted
    }
    val percentText = if (delta != 0L && percent != null && abs(percent) > 0) {
        "（${abs(percent)}%）"
    } else {
        ""
    }
    val deltaText = when {
        delta < 0L -> "少花 ${formatMoney(-delta)}$percentText"
        delta > 0L -> "多花 ${formatMoney(delta)}$percentText"
        else -> "持平"
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "较${comparison.periodLabel}",
            style = AppType.Label,
            color = Muted
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = deltaText,
            style = AppType.Label,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    Spacer(Modifier.height(2.dp))
    Text(
        text = comparison.basisLabel,
        style = AppType.Micro,
        color = Faint
    )
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(label, style = AppType.Caption, color = Muted)
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = AppType.AmountLarge,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BudgetCard(state: ReportUiState, onOpenBudget: () -> Unit) {
    val budget = state.budgetMinor
    val overBudget = budget > 0L && state.budgetRemainingMinor < 0L

    ReportCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("预算", style = AppType.SectionTitle, color = Ink)
            Spacer(Modifier.weight(1f))
            if (budget > 0L) {
                Text(
                    text = "已用 ${budgetPercent(state.expenseMinor, budget)}%",
                    style = AppType.Micro,
                    color = Muted
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        if (budget <= 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.touchTarget)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Color.White.copy(alpha = 0.04f))
                    .then(
                        if (state.isCurrentMonth) {
                            Modifier.clickable(onClick = onOpenBudget)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (state.isCurrentMonth) "还没设置本月预算" else "该月未设置预算",
                        style = AppType.BodyStrong,
                        color = Muted
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (state.isCurrentMonth) {
                            "设置后可看预算还剩多少、每天可花多少"
                        } else {
                            "预算按自然月设置；每天可花只在当前月计算"
                        },
                        style = AppType.Micro,
                        color = Faint
                    )
                }
                if (state.isCurrentMonth) {
                    Spacer(Modifier.width(8.dp))
                    Text("去设置", style = AppType.Label, color = Blue)
                    Icon(
                        imageVector = UiIcons.ChevronRight,
                        contentDescription = null,
                        tint = Blue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "已花 ${formatMoney(state.expenseMinor)}",
                    style = AppType.Micro,
                    color = Muted
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (overBudget) {
                        "超支 ${formatMoney(-state.budgetRemainingMinor)}"
                    } else {
                        "预算还剩 ${formatMoney(state.budgetRemainingMinor)}"
                    },
                    style = AppType.Micro,
                    color = if (overBudget) Amber else Muted
                )
            }
            Spacer(Modifier.height(6.dp))
            BudgetBar(
                spentFraction = (state.expenseMinor.toFloat() / budget.toFloat())
                    .coerceIn(0f, 1f),
                overBudget = overBudget
            )
            Spacer(Modifier.height(8.dp))
            if (state.isCurrentMonth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "每天可花 ${formatMoney(state.dailySpendableMinor)}",
                        style = AppType.Micro,
                        color = Ink
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "剩 ${state.daysLeftInMonth} 天（含今天）",
                        style = AppType.Micro,
                        color = Faint
                    )
                }
            } else {
                Text(
                    text = "每天可花只在当前月计算",
                    style = AppType.Micro,
                    color = Faint
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (state.isCurrentMonth) {
                    "口径：预算剩余 ÷ 本月剩余天数（含今天），向下取整；与概览一致"
                } else {
                    "口径：预算 − 当月支出；每天可花只在当前月计算"
                },
                style = AppType.Micro,
                color = Faint
            )
        }
    }
}

@Composable
private fun BudgetBar(spentFraction: Float, overBudget: Boolean) {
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
}

@Composable
private fun TrendCard(state: ReportUiState) {
    val isMonth = state.mode == ReportMode.Month
    val maxValue = state.months.maxOfOrNull {
        maxOf(it.expenseMinor + it.forecastExpenseMinor, it.incomeMinor)
    } ?: 0L
    val forecastTotal = state.months
        .firstOrNull { it.forecastExpenseMinor > 0L }
        ?.forecastExpenseMinor
        ?: 0L

    ReportCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isMonth) "近 6 个月" else "全年",
                style = AppType.SectionTitle,
                color = Ink
            )
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendItem("支出", Blue)
                LegendItem("收入", Positive)
                HatchedLegendItem("预计", Blue)
            }
        }

        if (maxValue <= 0L) {
            EmptyReportState(
                title = "还没有支出或收入记录",
                caption = "记一笔后这里会出现趋势",
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.months.forEach { month ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Row(
                                modifier = Modifier.fillMaxHeight(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                ExpenseBar(month, maxValue)
                                ValueBar(month.incomeMinor, maxValue, Positive)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(month.label, style = AppType.Micro, color = Faint)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = if (forecastTotal > 0L) {
                "本月预计 ${formatMoney(forecastTotal)}（斜纹）= 今天至月底剩余待扣，与概览一致"
            } else {
                "预计（斜纹）只在查看本月 / 今年时，显示今天至月底的剩余待扣"
            },
            style = AppType.Micro,
            color = Faint
        )
    }
}

@Composable
private fun ExpenseBar(month: MonthBar, maxValue: Long) {
    val total = month.expenseMinor + month.forecastExpenseMinor
    if (total <= 0L) {
        EmptyBar()
        return
    }
    val fraction = (total.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .width(7.dp)
            .fillMaxHeight(fraction.coerceAtLeast(0.02f))
            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
    ) {
        if (month.forecastExpenseMinor > 0L) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(month.forecastExpenseMinor.toFloat())
                    .hatchedSurface(
                        base = Blue.copy(alpha = 0.16f),
                        stripe = Blue.copy(alpha = 0.82f)
                    )
            )
        }
        if (month.expenseMinor > 0L) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(month.expenseMinor.toFloat())
                    .background(Blue)
            )
        }
    }
}

@Composable
private fun ValueBar(value: Long, maxValue: Long, color: Color) {
    if (value <= 0L) {
        EmptyBar()
        return
    }
    val fraction = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .width(7.dp)
            .fillMaxHeight(fraction.coerceAtLeast(0.02f))
            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            .background(color)
    )
}

@Composable
private fun EmptyBar() {
    Box(
        modifier = Modifier
            .width(7.dp)
            .height(2.dp)
            .background(Color.White.copy(alpha = 0.08f))
    )
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = AppType.Micro, color = Faint)
    }
}

@Composable
private fun HatchedLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(2.dp))
                .hatchedSurface(
                    base = color.copy(alpha = 0.16f),
                    stripe = color.copy(alpha = 0.82f)
                )
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = AppType.Micro, color = Faint)
    }
}

@Composable
private fun CategoryCard(state: ReportUiState) {
    val total = state.categories.sumOf { it.amountMinor }
    ReportCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("花在哪儿", style = AppType.SectionTitle, color = Ink)
            Spacer(Modifier.weight(1f))
            Text("按支出占比", style = AppType.Micro, color = Faint)
        }
        Spacer(Modifier.height(12.dp))

        if (state.categories.isEmpty()) {
            EmptyReportState(
                title = "还没有支出分类",
                caption = "记一笔或导入账单后，这里会按分类汇总"
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Donut(state.categories, total)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    state.categories.forEach { slice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(categoryAccent(slice.colorHex, slice.name))
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = slice.name,
                                style = AppType.Caption,
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatMoney(slice.amountMinor),
                                    style = AppType.AmountTiny,
                                    color = Ink,
                                    maxLines = 1
                                )
                                Text(
                                    text = sharePercent(slice.amountMinor, total),
                                    style = AppType.Micro,
                                    color = Faint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Donut(slices: List<CategorySlice>, total: Long) {
    val top = slices.firstOrNull()
    Box(
        modifier = Modifier.size(118.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )
            if (total > 0L) {
                var start = -90f
                slices.forEach { slice ->
                    val sweep = slice.amountMinor.toFloat() / total.toFloat() * 360f
                    if (sweep > 0f) {
                        drawArc(
                            color = categoryAccent(slice.colorHex, slice.name),
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    start += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (total > 0L && top != null) {
                    "${(top.amountMinor * 100.0 / total).roundToInt()}%"
                } else {
                    "0%"
                },
                style = AppType.AmountMedium,
                color = Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = top?.name ?: "暂无",
                style = AppType.Micro,
                color = Faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 78.dp)
            )
        }
    }
}

@Composable
private fun MerchantCard(state: ReportUiState) {
    ReportCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("商户排行", style = AppType.SectionTitle, color = Ink)
            Spacer(Modifier.weight(1f))
            Text(
                text = if (state.mode == ReportMode.Month) "本月" else "全年",
                style = AppType.Micro,
                color = Faint
            )
        }

        if (state.merchants.isEmpty()) {
            EmptyReportState(
                title = "还没有商户数据",
                caption = "记账后这里会显示消费次数和金额排行"
            )
        } else {
            val topAmount = state.merchants.first().amountMinor.coerceAtLeast(1L)
            state.merchants.forEachIndexed { index, merchant ->
                if (index > 0) {
                    Spacer(Modifier.height(12.dp))
                } else {
                    Spacer(Modifier.height(6.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MerchantIcon(
                        name = merchant.name,
                        categoryName = merchant.categoryName,
                        colorHex = merchant.categoryColor,
                        size = 36.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = merchant.name,
                                style = AppType.BodyStrong,
                                color = Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatMoney(merchant.amountMinor),
                                style = AppType.AmountSmall,
                                color = Ink,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${merchant.count} 次",
                            style = AppType.Caption,
                            color = Faint
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(
                                        (merchant.amountMinor.toFloat() / topAmount.toFloat())
                                            .coerceIn(0f, 1f)
                                    )
                                    .fillMaxHeight()
                                    .background(Blue)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsCard(state: ReportUiState) {
    val insights = buildReportInsights(
        mode = state.mode,
        isCurrentPeriod = state.isCurrentPeriod,
        isCurrentMonth = state.isCurrentMonth,
        budgetMinor = state.budgetMinor,
        expenseMinor = state.expenseMinor,
        comparison = state.comparison,
        daysLeftInMonth = state.daysLeftInMonth,
        upcomingSubCount = state.upcomingSubCount,
        upcomingTotalMinor = state.upcomingTotalMinor,
        money = ::formatMoney
    )
    ReportCard(contentPadding = 0.dp) {
        if (insights.isEmpty()) {
            EmptyReportState(
                title = "还没有足够的本地数据",
                caption = "记几笔、设置预算或添加周期账单后，这里会出现统计",
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        } else {
            insights.forEachIndexed { index, insight ->
                if (index > 0) {
                    HorizontalDivider(
                        color = LineSoft,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
                ReportInsightRow(insight)
            }
        }
    }
}

@Composable
private fun ReportInsightRow(insight: OverviewInsight) {
    val icon = when (insight.tone) {
        InsightTone.Budget -> UiIcons.Wallet
        InsightTone.Comparison -> UiIcons.TrendingUp
        InsightTone.Fixed -> UiIcons.Calendar
    }
    val tint = when (insight.tone) {
        InsightTone.Budget -> Blue
        InsightTone.Comparison -> CategoryTeal
        InsightTone.Fixed -> Amber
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
private fun EmptyReportState(
    title: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = AppType.Body, color = Muted)
        Spacer(Modifier.height(3.dp))
        Text(
            text = caption,
            style = AppType.Caption,
            color = Faint,
            textAlign = TextAlign.Center
        )
    }
}

private fun sharePercent(amountMinor: Long, totalMinor: Long): String {
    if (totalMinor <= 0L) return "0%"
    return String.format(
        Locale.CHINA,
        "%.1f%%",
        amountMinor * 100.0 / totalMinor
    )
}

private fun Modifier.hatchedSurface(
    base: Color,
    stripe: Color,
    stripeWidth: Dp = 1.2.dp,
    step: Dp = 5.dp
): Modifier = drawBehind {
    drawRect(color = base)
    val stripePx = stripeWidth.toPx()
    val stepPx = step.toPx()
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(
            color = stripe,
            start = Offset(x, size.height),
            end = Offset(x + size.height, 0f),
            strokeWidth = stripePx
        )
        x += stepPx
    }
}
