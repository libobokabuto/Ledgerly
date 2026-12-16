package com.example.shouzhang.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.ui.theme.AppType
import com.example.shouzhang.ui.theme.Faint
import com.example.shouzhang.ui.theme.Ink
import com.example.shouzhang.ui.theme.Muted
import com.example.shouzhang.ui.theme.Spacing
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
    val shownTransfers = remember(relatedTransfers) { relatedTransfers.take(5) }
    val zone = remember { ZoneId.systemDefault() }
    val grouped = remember(items, zone) {
        items.groupBy {
            Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zone).toLocalDate()
        }
    }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        item(key = "header") {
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
                        style = AppType.ScreenTitle,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        account?.let {
                            "${accountTypeLabel(it.type)} · ${items.size + relatedTransfers.size} 笔"
                        } ?: "",
                        style = AppType.Caption,
                        color = Muted
                    )
                }
            }
        }

        if (account != null) {
            item(key = "account-card") {
                Spacer(Modifier.height(Spacing.lg))
                AccountDetailCard(account)
            }
        }

        if (relatedTransfers.isNotEmpty()) {
            item(key = "transfers-header") {
                Spacer(Modifier.height(Spacing.xl))
                SectionHeader(title = "转账", hint = "${relatedTransfers.size} 笔")
                Spacer(Modifier.height(Spacing.sm))
            }
            items(shownTransfers, key = { "transfer-${it.id}" }) { transfer ->
                TransferTicket(
                    transfer = transfer,
                    accountId = accountId,
                    accounts = accounts,
                    modifier = Modifier.padding(bottom = Spacing.sm)
                )
            }
        }

        item(key = "transactions-header") {
            Spacer(Modifier.height(if (relatedTransfers.isEmpty()) Spacing.xl else Spacing.md))
            SectionHeader(
                title = "流水",
                hint = if (items.isEmpty()) null else "${items.size} 笔"
            )
            Spacer(Modifier.height(Spacing.xs))
        }

        if (items.isEmpty()) {
            item(key = "transactions-empty") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (relatedTransfers.isEmpty()) "这个账户还没有流水" else "没有收支流水",
                        style = AppType.Body,
                        color = Faint
                    )
                }
            }
        } else {
            grouped.forEach { (date, dayItems) ->
                item(key = "date-$date") { AccountDateHeader(date) }
                items(dayItems, key = { it.transaction.id }) { item ->
                    TransactionTicket(
                        item = item,
                        onClick = { onTransactionClick(item) },
                        modifier = Modifier.padding(bottom = Spacing.sm)
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountDateHeader(date: LocalDate) {
    Row(
        modifier = Modifier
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
