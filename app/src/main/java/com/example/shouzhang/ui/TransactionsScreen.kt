package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.Bg
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.LineSoft
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Positive
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun TransactionsScreen(
    onBack: () -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit,
    viewModel: TransactionsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val zone = remember { ZoneId.systemDefault() }
    val grouped = remember(state.transactions) {
        state.transactions.groupBy {
            Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zone).toLocalDate()
        }
    }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("全部流水", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(
                    if (state.transactions.isEmpty()) "还没有记账" else "${state.transactions.size} 笔",
                    fontSize = 10.5.sp,
                    color = Faint
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Faint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                singleLine = true,
                textStyle = TextStyle(fontSize = 13.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (state.query.isEmpty()) {
                        Text("搜索商户、分类、账户", fontSize = 12.sp, color = Faint)
                    }
                    inner()
                }
            )
            if (state.query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "清空",
                    tint = Faint,
                    modifier = Modifier
                        .size(17.dp)
                        .clickable { viewModel.setQuery("") }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        if (state.transactions.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (state.query.isBlank()) "还没有记账" else "没有找到相关流水",
                    fontSize = 12.sp,
                    color = Faint
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                grouped.forEach { (date, items) ->
                    item(key = "date-$date") {
                        DateHeader(date)
                    }
                    items(items, key = { it.transaction.id }) { item ->
                        TransactionListRow(item) { onTransactionClick(item) }
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DateHeader(date: LocalDate) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "${date.monthValue}月${date.dayOfMonth}日 ${weekdayLabel(date)}",
            fontSize = 11.sp,
            color = Muted
        )
        Spacer(Modifier.weight(1f))
        if (date == LocalDate.now()) {
            Text("今天", fontSize = 10.sp, color = Faint)
        }
    }
}

@Composable
private fun TransactionListRow(
    item: TransactionWithDetails,
    onClick: () -> Unit
) {
    val tx = item.transaction
    val isExpense = tx.type == "EXPENSE"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TransactionIcon(
            note = tx.note,
            categoryName = item.categoryName,
            colorHex = item.categoryColor
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                tx.note.ifBlank { item.categoryName ?: "未分类" },
                fontSize = 13.sp,
                color = Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${transactionTimeLabel(tx.occurredAt)} · ${item.accountName ?: "未选账户"}",
                fontSize = 10.5.sp,
                color = Faint
            )
        }
        Text(
            formatSignedMoney(tx.amountMinor, isExpense),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isExpense) Ink else Positive
        )
    }
}
