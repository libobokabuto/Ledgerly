package com.example.shouzhang.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Blue
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Surface
import com.example.shouzhang.ui.theme.SurfaceHigh
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun ReportScreen(
    onToast: (String) -> Unit,
    viewModel: ReportViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 138.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("${today.year}年", fontSize = 11.5.sp, color = Muted)
                Spacer(Modifier.height(2.dp))
                Text(
                    "报告",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-0.6f).sp
                )
            }
            SegControl(state.mode) { viewModel.setMode(it) }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Outlined.ChevronLeft,
                contentDescription = "上一个周期",
                tint = Muted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { viewModel.previous() }
            )
            Text(
                state.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 26.dp)
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "下一个周期",
                tint = Muted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { viewModel.next() }
            )
            Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        SummaryCard(state, today)

        Spacer(Modifier.height(12.dp))
        CategoryCard(state)

        Spacer(Modifier.height(12.dp))
        TrendCard(state)

        Spacer(Modifier.height(12.dp))
        MerchantCard(state)
    }
}

@Composable
private fun SegControl(selected: ReportMode, onChange: (ReportMode) -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.055f))
            .padding(3.dp)
    ) {
        ReportMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Box(
                Modifier
                    .width(44.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { onChange(mode) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (mode == ReportMode.Month) "月" else "年",
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Ink else Muted
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(state: ReportUiState, today: LocalDate) {
    val shape = RoundedCornerShape(18.dp)
    val isMonth = state.mode == ReportMode.Month
    val percent = budgetPercent(state.expenseMinor, state.budgetMinor)
    val remaining = state.budgetMinor - state.expenseMinor
    val fraction = if (state.budgetMinor > 0) {
        (state.expenseMinor.toFloat() / state.budgetMinor.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(SurfaceHigh, Surface)))
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${state.title}支出", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.weight(1f))
            if (isMonth && state.previousExpenseMinor > 0) {
                val delta = state.expenseMinor - state.previousExpenseMinor
                Text(
                    "较上月 ${if (delta >= 0) "+" else "-"}${formatMoney(abs(delta))}",
                    fontSize = 10.5.sp,
                    color = Amber
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "¥${formatWhole(state.expenseMinor)}",
                style = AppType.AmountHero,
                color = Ink
            )
            Text(
                ".${formatCents(state.expenseMinor)}",
                style = AppType.AmountHeroFraction,
                color = Ink,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${state.transactionCount} 笔",
                fontSize = 11.5.sp,
                color = Faint,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Stat("收入", formatMoney(state.incomeMinor), Positive, Modifier.weight(1f))
            Stat("结余", formatBalance(state.balanceMinor), Ink, Modifier.weight(1f))
            val average = if (state.mode == ReportMode.Year) {
                val year = state.title.filter { it.isDigit() }.toIntOrNull() ?: today.year
                val months = if (today.year == year) today.monthValue else 12
                state.expenseMinor / months.coerceAtLeast(1)
            } else {
                state.dailyAverageMinor
            }
            Stat(
                if (state.mode == ReportMode.Year) "月均支出" else "日均支出",
                formatMoney(average),
                Ink,
                Modifier.weight(1f)
            )
        }

        if (isMonth && state.budgetMinor > 0) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = LineSoft, thickness = 1.dp)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("预算已用 $percent%", fontSize = 10.5.sp, color = Muted)
                Text(
                    if (remaining >= 0) "还剩 ${formatMoney(remaining)}"
                    else "超支 ${formatMoney(-remaining)}",
                    fontSize = 10.5.sp,
                    color = if (remaining >= 0) Muted else Amber
                )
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
}

@Composable
private fun Stat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(label, fontSize = 10.sp, color = Faint)
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = ShouzhangNumeric,
            color = color
        )
    }
}

@Composable
private fun CategoryCard(state: ReportUiState) {
    val shape = RoundedCornerShape(18.dp)
    val total = state.categories.sumOf { it.amountMinor }
    val top = state.categories.firstOrNull()

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("花在哪儿", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.weight(1f))
            Text("按分类", fontSize = 10.5.sp, color = Faint)
        }
        Spacer(Modifier.height(12.dp))

        if (state.categories.isEmpty()) {
            Text("还没有支出", fontSize = 12.sp, color = Faint)
        } else {
            val slices = remember(state.categories) {
                if (state.categories.size > 4) {
                    state.categories.take(3) + CategorySlice(
                        name = "其他",
                        colorHex = "#4A4F5C",
                        amountMinor = state.categories.drop(3).sumOf { it.amountMinor }
                    )
                } else {
                    state.categories
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Donut(slices = slices, total = total, top = top)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    slices.forEach { slice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(slice.name, slice.colorHex))
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(slice.name, fontSize = 11.5.sp, color = Muted)
                            Spacer(Modifier.weight(1f))
                            Text(
                                formatMoney(slice.amountMinor),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = ShouzhangNumeric,
                                color = Ink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Donut(
    slices: List<CategorySlice>,
    total: Long,
    top: CategorySlice?
) {
    Box(
        modifier = Modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            if (total <= 0) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = (size.minDimension - stroke) / 2f,
                    style = Stroke(width = stroke)
                )
            } else {
                var start = -90f
                slices.forEach { slice ->
                    val sweep = slice.amountMinor.toFloat() / total.toFloat() * 360f
                    drawArc(
                        color = categoryColor(slice.name, slice.colorHex),
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                    start += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val percent = if (total > 0 && top != null) {
                (top.amountMinor * 100.0 / total).toInt()
            } else {
                0
            }
            Text(
                "$percent%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = ShouzhangNumeric,
                color = Ink
            )
            Text(top?.name ?: "暂无", fontSize = 9.5.sp, color = Faint)
        }
    }
}

@Composable
private fun TrendCard(state: ReportUiState) {
    val shape = RoundedCornerShape(18.dp)
    val isMonth = state.mode == ReportMode.Month
    val maxValue = state.months.maxOfOrNull {
        maxOf(it.expenseMinor, it.incomeMinor)
    } ?: 0L

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isMonth) "近 6 个月" else "全年",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendDot("支出", Color(0xFF8FB4E8))
                LegendDot("收入", Color(0xFF3A5478))
            }
        }

        if (maxValue <= 0L) {
            Text(
                "记账后这里会出现趋势",
                fontSize = 11.5.sp,
                color = Faint,
                modifier = Modifier.padding(vertical = 22.dp)
            )
        } else {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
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
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Bar(month.expenseMinor, maxValue, Color(0xFF8FB4E8))
                                Bar(month.incomeMinor, maxValue, Color(0xFF3A5478))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(month.label, fontSize = 8.5.sp, color = Faint)
                    }
                }
            }
        }
    }
}

@Composable
private fun Bar(value: Long, max: Long, color: Color) {
    val height = if (max <= 0) 2.dp else (value.toFloat() / max.toFloat() * 96f).dp
    Box(
        Modifier
            .width(7.dp)
            .height(if (value <= 0) 2.dp else height.coerceAtLeast(2.dp))
            .clip(RoundedCornerShape(2.dp))
            .background(if (value <= 0) color.copy(alpha = 0.18f) else color)
    )
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 9.5.sp, color = Faint)
    }
}

@Composable
private fun MerchantCard(state: ReportUiState) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface)
            .border(1.dp, Line, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("商户排行", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.weight(1f))
            Text(if (state.mode == ReportMode.Month) "本月" else "全年", fontSize = 10.5.sp, color = Faint)
        }
        Spacer(Modifier.height(8.dp))

        if (state.merchants.isEmpty()) {
            Text("还没有支出", fontSize = 12.sp, color = Faint)
        } else {
            val top = state.merchants.first().amountMinor.coerceAtLeast(1)
            state.merchants.forEach { merchant ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(merchant.name, fontSize = 12.sp, color = Ink, modifier = Modifier.weight(1f))
                    Text("${merchant.count} 次", fontSize = 9.5.sp, color = Faint)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatMoney(merchant.amountMinor),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = ShouzhangNumeric,
                        color = Ink
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(merchant.amountMinor.toFloat() / top.toFloat())
                            .fillMaxHeight()
                            .background(Blue)
                    )
                }
            }
        }
    }
}
private fun categoryColor(name: String, fallback: String): Color = when (name) {
    "居住" -> Color(0xFF5B8DEF)
    "购物" -> Color(0xFFE08060)
    "餐饮" -> Color(0xFFD99A5B)
    "咖啡" -> Color(0xFFC9CBD2)
    "交通" -> Color(0xFF7FA0E6)
    else -> colorFromHex(fallback)
}
