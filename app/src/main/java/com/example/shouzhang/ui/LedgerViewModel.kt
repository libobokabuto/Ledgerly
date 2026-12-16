package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class OverviewUiState(
    val monthLabel: String = "",
    val expenseMinor: Long = 0,
    val incomeMinor: Long = 0,
    val balanceMinor: Long = 0,
    val transactionCount: Int = 0,
    val budgetMinor: Long = 0,
    val recent: List<TransactionWithDetails> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val dueCount: Int = 0,
    val dueTotalMinor: Long = 0,
    val tomorrowCount: Int = 0,
    val negativeCount: Int = 0,
    val debtTotalMinor: Long = 0,
    val quickAmounts: Map<String, Long> = emptyMap()
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    private val today = LocalDate.now()
    private val yearMonth = YearMonth.from(today)
    private val zone = ZoneId.systemDefault()
    private val monthStart = yearMonth.atDay(1)
        .atStartOfDay(zone).toInstant().toEpochMilli()
    private val monthEnd = yearMonth.plusMonths(1).atDay(1)
        .atStartOfDay(zone).toInstant().toEpochMilli()

    val categories = repository.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val monthTransactions = repository.observeMonth(monthStart, monthEnd)
    private val recentTransactions = repository.observeRecent(3)
    private val budget = repository.observeBudget(yearMonth.toString())
    private val subscriptions = repository.subscriptions

    val uiState = combine(
        monthTransactions,
        recentTransactions,
        budget,
        subscriptions,
        accounts
    ) { transactions, recent, currentBudget, subs, accountList ->
        val expense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amountBaseMinor }
        val income = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amountBaseMinor }

        val dueSubs = subs.filter {
            YearMonth.from(LocalDate.ofEpochDay(it.nextDueEpochDay)) == yearMonth
        }
        val quickAmounts = recent
            .filter { it.transaction.type == "EXPENSE" }
            .groupBy { it.categoryName ?: "" }
            .mapValues { (_, items) ->
                items.maxByOrNull { it.transaction.occurredAt }
                    ?.transaction?.amountBaseMinor ?: 0L
            }

        OverviewUiState(
            monthLabel = "${yearMonth.monthValue}月",
            expenseMinor = expense,
            incomeMinor = income,
            balanceMinor = income - expense,
            transactionCount = transactions.count { it.type == "EXPENSE" },
            budgetMinor = currentBudget?.amountMinor ?: 0,
            recent = recent,
            subscriptions = dueSubs.take(2),
            dueCount = dueSubs.size,
            dueTotalMinor = dueSubs.sumOf { it.amountMinor },
            tomorrowCount = dueSubs.count {
                LocalDate.ofEpochDay(it.nextDueEpochDay) == today.plusDays(1)
            },
            negativeCount = accountList.count { it.balanceMinor < 0 },
            debtTotalMinor = accountList.filter { it.balanceMinor < 0 }
                .sumOf { -it.balanceMinor },
            quickAmounts = quickAmounts
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OverviewUiState(monthLabel = "${yearMonth.monthValue}月")
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedIfNeeded()
            repository.ensureDefaultIncomeCategories()
        }
    }

    fun addTransaction(
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String = "",
        occurredAt: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addTransaction(
                type,
                amountMinor,
                categoryId,
                accountId,
                note,
                merchant,
                occurredAt
            )
        }
    }

    fun deleteTransaction(id: Long, onDeleted: (TransactionEntity?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val deleted = runCatching { repository.deleteTransaction(id) }.getOrNull()
            withContext(Dispatchers.Main) { onDeleted(deleted) }
        }
    }

    fun restoreDeletedTransaction(tx: TransactionEntity, onFinished: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val restored = runCatching { repository.restoreDeletedTransaction(tx) }
                .getOrDefault(false)
            withContext(Dispatchers.Main) { onFinished(restored) }
        }
    }

    fun updateTransaction(
        id: Long,
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String = "",
        occurredAt: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTransaction(
                id,
                type,
                amountMinor,
                categoryId,
                accountId,
                note,
                merchant,
                occurredAt
            )
        }
    }

    fun resetToPersonalLedger() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetToPersonalLedger()
        }
    }
}
