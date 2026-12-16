package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Radius
import com.example.shouzhang.ui.theme.ShouzhangSans
import com.example.shouzhang.ui.theme.Sizes
import com.example.shouzhang.ui.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun TransactionsScreen(
    onBack: () -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit,
    onAdd: () -> Unit = {},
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
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = UiIcons.ArrowLeft,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("全部流水", style = AppType.ScreenTitle, color = Ink)
                Text(
                    if (state.transactions.isEmpty()) "还没有流水" else "${state.transactions.size} 笔",
                    style = AppType.Caption,
                    color = Faint
                )
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.touchTarget)
                .clip(RoundedCornerShape(Radius.sm))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = UiIcons.Search,
                contentDescription = null,
                tint = Faint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = ShouzhangSans,
                    fontSize = 13.sp,
                    color = Ink
                ),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (state.query.isEmpty()) {
                        Text("搜索商户、分类、账户", style = AppType.Caption, color = Faint)
                    }
                    inner()
                }
            )
            if (state.query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(Sizes.touchTarget)
                        .clickable { viewModel.setQuery("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = UiIcons.Close,
                        contentDescription = "清空",
                        tint = Faint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xs))
        if (state.transactions.isEmpty()) {
            if (state.query.isBlank()) {
                EmptyStateCard(
                    icon = UiIcons.Receipt,
                    title = "还没有流水",
                    caption = "记下第一笔，或者把支付宝 / 微信账单导入到这里",
                    actionLabel = "记一笔",
                    onAction = onAdd,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                EmptyStateCard(
                    icon = UiIcons.Search,
                    title = "没有找到相关流水",
                    caption = "换个关键词，或清空搜索查看全部流水",
                    actionLabel = "清空搜索",
                    onAction = { viewModel.setQuery("") },
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                grouped.forEach { (date, items) ->
                    item(key = "date-$date") {
                        DateHeader(date, Modifier.animateItem())
                    }
                    items(items, key = { it.transaction.id }) { item ->
                        TransactionTicket(
                            item = item,
                            onClick = { onTransactionClick(item) },
                            modifier = Modifier
                                .animateItem()
                                .padding(bottom = Spacing.sm)
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DateHeader(date: LocalDate, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "${date.monthValue}月${date.dayOfMonth}日 ${weekdayLabel(date)}",
            style = AppType.Caption,
            color = Muted
        )
        Spacer(Modifier.weight(1f))
        if (date == LocalDate.now()) {
            Text("今天", style = AppType.Micro, color = Faint)
        }
    }
}
