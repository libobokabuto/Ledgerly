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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.shouzhang.ui.theme.Red
import com.example.shouzhang.ui.theme.ShouzhangNumeric
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun AccountDetailScreen(
    accountId: Long,
    onBack: () -> Unit,
    onTransactionClick: (TransactionWithDetails) -> Unit,
    accountViewModel: AccountViewModel = viewModel(),
    transactionsViewModel: TransactionsViewModel = viewModel(),
    transferViewModel: TransferViewModel = viewModel()
) {
    val accounts by accountViewModel.accounts.collectAsStateWithLifecycle()
    val state by transactionsViewModel.uiState.collectAsStateWithLifecycle()
    val allTransfers by transferViewModel.transfers.collectAsStateWithLifecycle()
    val account = accounts.firstOrNull { it.id == accountId }
    val items = remember(state.transactions, accountId) {
        state.transactions.filter { it.transaction.accountId == accountId }
    }
    val relatedTransfers = remember(allTransfers, accountId) {
        allTransfers.filter {
            it.fromAccountId == accountId || it.toAccountId == accountId
        }
    }
    val zone = remember { ZoneId.systemDefault() }
    val grouped = remember(items, zone) {
        items.groupBy {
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
                Text(
                    account?.name ?: "账户详情",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Text(
                    account?.let { "${accountTypeLabel(it.type)} · ${items.size + relatedTransfers.size} 笔" } ?: "",
                    fontSize = 10.5.sp,
                    color = Faint
                )
            }
        }

        if (account != null) {
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(com.example.shouzhang.ui.theme.Surface, androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text("当前余额", fontSize = 10.5.sp, color = Muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    formatBalance(account.balanceMinor),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = ShouzhangNumeric,
                    color = if (account.balanceMinor < 0) Red else Ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${accountTypeLabel(account.type)} · ${account.currency}",
                    fontSize = 10.5.sp,
                    color = Faint
                )
            }
        }

        if (relatedTransfers.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("转账", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Muted)
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        com.example.shouzhang.ui.theme.Surface,
                        androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                    )
            ) {
                relatedTransfers.take(5).forEachIndexed { index, transfer ->
                    val isOut = transfer.fromAccountId == accountId
                    val otherId = if (isOut) transfer.toAccountId else transfer.fromAccountId
                    val other = accounts.firstOrNull { it.id == otherId }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (isOut) "转出到 ${other?.name ?: "账户"}"
                                else "转入自 ${other?.name ?: "账户"}",
                                fontSize = 12.5.sp,
                                color = Ink
                            )
                            Text(
                                Instant.ofEpochMilli(transfer.occurredAt)
                                    .atZone(zone)
                                    .toLocalDate()
                                    .let { "${it.monthValue}月${it.dayOfMonth}日" },
                                fontSize = 10.sp,
                                color = Faint
                            )
                        }
                        Text(
                            (if (isOut) "-" else "+") + formatMoney(transfer.amountMinor),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = ShouzhangNumeric,
                            color = if (isOut) Ink else Positive
                        )
                    }
                    if (index < relatedTransfers.take(5).lastIndex) {
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("流水", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Muted)
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (relatedTransfers.isEmpty()) "这个账户还没有流水" else "没有收支流水",
                    fontSize = 12.sp,
                    color = Faint
                )
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                grouped.forEach { (date, dayItems) ->
                    item(key = "date-$date") {
                        Text(
                            "${date.monthValue}月${date.dayOfMonth}日 ${weekdayLabel(date)}",
                            fontSize = 10.5.sp,
                            color = Faint,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    items(dayItems, key = { it.transaction.id }) { item ->
                        AccountTransactionRow(item) { onTransactionClick(item) }
                        HorizontalDivider(color = LineSoft, thickness = 1.dp)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun AccountTransactionRow(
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
            Text(
                transactionTimeLabel(tx.occurredAt),
                fontSize = 10.5.sp,
                color = Faint
            )
        }
        Text(
            formatSignedMoney(tx.amountMinor, isExpense),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = ShouzhangNumeric,
            color = if (isExpense) Ink else Positive
        )
    }
}
