package com.example.shouzhang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.Amber
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Line
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import com.example.shouzhang.ui.theme.Spacing
import com.example.shouzhang.ui.theme.Surface
import java.time.LocalDate
import java.util.Locale

@Composable
fun CalendarScreen(
    onAdd: () -> Unit,
    onToast: (String) -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit,
    viewModel: CalendarViewModel = viewModel()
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
                Text("${state.month.year}年", fontSize = 11.5.sp, color = Muted)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${state.month.monthValue}月",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-0.6f).sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StepperButton(Icons.Outlined.ChevronLeft, "上个月", viewModel::previousMonth)
                StepperButton(Icons.Outlined.ChevronRight, "下个月", viewModel::nextMonth)
                RoundIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "记一笔",
                    onClick = onAdd,
                    emphasized = true
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("支出", style = AppType.Caption, color = Muted)
            Text(
                formatMoney(state.monthExpenseMinor),
                style = AppType.AmountTiny,
                color = Ink
            )
            Text("收入", style = AppType.Caption, color = Muted)
            Text(
                formatMoney(state.monthIncomeMinor),
                style = AppType.AmountTiny,
                color = Positive
            )
        }

        Spacer(Modifier.height(10.dp))
        CalendarCard(
            state = state,
            today = today,
            onSelect = viewModel::selectDate
        )

        Spacer(Modifier.height(14.dp))
        val isToday = state.selectedDate == today
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                "${state.selectedDate.monthValue}月${state.selectedDate.dayOfMonth}日 " +
                    "${weekdayLabel(state.selectedDate)}" +
                    if (isToday) " · 今天" else "",
                style = AppType.SectionTitle,
                color = Ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                formatMoney(state.dayExpenseMinor),
                style = AppType.AmountTiny,
                color = Muted
            )
        }

        Spacer(Modifier.height(8.dp))
        if (state.dayTransactions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(Radius.lg))
                    .clickable(onClick = onAdd)
                    .padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("这天还没有记账", style = AppType.Body, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text("点这里记一笔", style = AppType.Caption, color = Faint)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.dayTransactions.forEach { item ->
                    TransactionTicket(item) { onTransactionClick(item) }
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = Color(0xFFA5A7AE),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CalendarCard(
    state: CalendarUiState,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit
) {
    val firstOffset = state.month.atDay(1).dayOfWeek.value - 1
    val days = state.month.lengthOfMonth()
    val rows = (firstOffset + days + 6) / 7

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Surface)
            .border(1.dp, Line, RoundedCornerShape(18.dp))
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth()) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    fontSize = 10.5.sp,
                    color = Faint,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val day = row * 7 + col - firstOffset + 1
                    if (day in 1..days) {
                        val date = state.month.atDay(day)
                        DayCell(
                            date = date,
                            amountMinor = state.dailyExpense[date] ?: 0,
                            selected = date == state.selectedDate,
                            today = date == today,
                            due = date in state.dueDates,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(date) }
                        )
                    } else {
                        Box(Modifier.weight(1f).height(58.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    amountMinor: Long,
    selected: Boolean,
    today: Boolean,
    due: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .height(58.dp)
            .padding(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    when {
                        selected -> Color.White.copy(alpha = 0.07f)
                        today -> Color.White.copy(alpha = 0.045f)
                        else -> Color.Transparent
                    }
                )
                .then(
                    if (selected && !today) {
                        Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                date.dayOfMonth.toString(),
                fontSize = 13.5.sp,
                lineHeight = 16.sp,
                fontWeight = if (today) FontWeight.SemiBold else FontWeight.Normal,
                fontFamily = ShouzhangNumeric,
                color = if (today) Red else Ink
            )
            if (amountMinor > 0) {
                Spacer(Modifier.height(1.dp))
                Text(
                    compactYuan(amountMinor),
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    maxLines = 1,
                    fontFamily = ShouzhangNumeric,
                    color = if (today) Red.copy(alpha = 0.75f) else Faint
                )
            }
        }
        if (today) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .width(14.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(Red)
            )
        }
        if (due) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 5.dp)
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(Amber)
            )
        }
    }
}

private fun compactYuan(minor: Long): String {
    val yuan = (minor + 50) / 100
    return when {
        yuan >= 1000 -> String.format(Locale.CHINA, "%.1fk", yuan / 1000.0)
        else -> yuan.toString()
    }
}
