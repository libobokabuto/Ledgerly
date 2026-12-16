package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.BudgetEntity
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
    val budgetRemainingMinor: Long = 0,
    val dailySpendableMinor: Long = 0,
    val daysLeftInMonth: Int = 0,
    val weekDays: List<WeekExpenseDay> = emptyList(),
    val weekTotalMinor: Long = 0,
    val netAssetsMinor: Long = 0,
    val accountCount: Int = 0,
    val upcomingSubCount: Int = 0,
    val upcomingTotalMinor: Long = 0,
    val nextSubscription: SubscriptionEntity? = null,
    val dueDaysNext7: Set<Long> = emptySet(),
    val monthToDateExpenseMinor: Long = 0,
    val previousMonthSamePeriodMinor: Long = 0,
    val recent: List<TransactionWithDetails> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val dueCount: Int = 0,
    val dueTotalMinor: Long = 0,
    val tomorrowCount: Int = 0,
    val negativeCount: Int = 0,
    val debtTotalMinor: Long = 0,
    val quickAmounts: Map<String, Long> = emptyMap()
)

private data class OverviewInputs(
    val monthTransactions: List<TransactionEntity>,
    val weekTransactions: List<TransactionEntity>,
    val previousPeriodTransactions: List<TransactionEntity>,
    val recent: List<TransactionWithDetails>,
    val budget: BudgetEntity?
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    private val today = LocalDate.now()
    private val yearMonth = YearMonth.from(today)
    private val zone = ZoneId.systemDefault()
    private val monthStartDate = yearMonth.atDay(1)
    private val monthStart = monthStartDate
        .atStartOfDay(zone).toInstant().toEpochMilli()
    private val monthEnd = yearMonth.plusMonths(1).atDay(1)
        .atStartOfDay(zone).toInstant().toEpochMilli()
    private val weekStartDate = startOfWeek(today)
    private val weekStart = weekStartDate.atStartOfDay(zone).toInstant().toEpochMilli()
    private val weekEnd = weekStartDate.plusDays(7)
        .atStartOfDay(zone).toInstant().toEpochMilli()
    private val previousMonth = yearMonth.minusMonths(1)
    private val previousPeriodEndDate = previousMonth.atDay(
        minOf(today.dayOfMonth, previousMonth.lengthOfMonth())
    )
    private val previousPeriodStart = previousMonth.atDay(1)
        .atStartOfDay(zone).toInstant().toEpochMilli()
    private val previousPeriodEnd = previousPeriodEndDate.plusDays(1)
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
    private val weekTransactions = repository.observeMonth(weekStart, weekEnd)
    private val previousPeriodTransactions = repository.observeMonth(
        previousPeriodStart,
        previousPeriodEnd
    )
    private val recentTransactions = repository.observeRecent(3)
    private val budget = repository.observeBudget(yearMonth.toString())
    private val subscriptions = repository.subscriptions

    val uiState = combine(
        combine(
            monthTransactions,
            weekTransactions,
            previousPeriodTransactions,
            recentTransactions,
            budget
        ) { transactions, week, previous, recent, currentBudget ->
            OverviewInputs(
                monthTransactions = transactions,
                weekTransactions = week,
                previousPeriodTransactions = previous,
                recent = recent,
                budget = currentBudget
            )
        },
        subscriptions,
        accounts
    ) { inputs, subs, accountList ->
        val transactions = inputs.monthTransactions
        val recent = inputs.recent
        val currentBudget = inputs.budget
        val expense = transactions
            .filter { it.type == "EXPENSE" }
            .sumOf { it.amountBaseMinor }
        val income = transactions
            .filter { it.type == "INCOME" }
            .sumOf { it.amountBaseMinor }

        val monthSubs = subs.filter {
            YearMonth.from(LocalDate.ofEpochDay(it.nextDueEpochDay)) == yearMonth
        }
        val todayEpoch = today.toEpochDay()
        val tomorrowEpoch = today.plusDays(1).toEpochDay()
        // "本月剩余待扣" = 下次扣款日从今天到月底的周期账单。
        val remainingSubs = monthSubs.filter { it.nextDueEpochDay >= todayEpoch }
        val quickAmounts = recent
            .filter { it.transaction.type == "EXPENSE" }
            .groupBy { it.categoryName ?: "" }
            .mapValues { (_, items) ->
                items.maxByOrNull { it.transaction.occurredAt }
                    ?.transaction?.amountBaseMinor ?: 0L
            }
        val budgetMinor = currentBudget?.amountMinor ?: 0L
        val remainingBudget = budgetMinor - expense
        val daysLeft = daysLeftInMonth(today)
        val monthToDateExpense = expenseInDateRange(
            transactions = transactions,
            startInclusive = monthStartDate,
            endInclusive = today,
            zone = zone
        )
        val previousSamePeriodExpense = expenseInDateRange(
            transactions = inputs.previousPeriodTransactions,
            startInclusive = previousMonth.atDay(1),
            endInclusive = previousPeriodEndDate,
            zone = zone
        )
        val weekDays = weeklyExpenseDays(
            transactions = inputs.weekTransactions,
            weekStart = weekStartDate,
            zone = zone
        )
        val upcomingSubTotal = remainingSubs.sumOf { it.amountMinor }
        val dueDaysNext7 = subs.asSequence()
            .map { it.nextDueEpochDay }
            .filter { it in todayEpoch..(todayEpoch + 6) }
            .toSet()
        OverviewUiState(
            monthLabel = "${yearMonth.monthValue}月",
            expenseMinor = expense,
            incomeMinor = income,
            balanceMinor = income - expense,
            transactionCount = transactions.count { it.type == "EXPENSE" },
            budgetMinor = budgetMinor,
            budgetRemainingMinor = remainingBudget,
            dailySpendableMinor = dailySpendableMinor(remainingBudget, daysLeft),
            daysLeftInMonth = daysLeft,
            weekDays = weekDays,
            weekTotalMinor = weekDays.sumOf { it.amountMinor },
            netAssetsMinor = accountList.sumOf { it.balanceMinor },
            accountCount = accountList.size,
            upcomingSubCount = remainingSubs.size,
            upcomingTotalMinor = upcomingSubTotal,
            nextSubscription = subs.firstOrNull(),
            dueDaysNext7 = dueDaysNext7,
            monthToDateExpenseMinor = monthToDateExpense,
            previousMonthSamePeriodMinor = previousSamePeriodExpense,
            recent = recent,
            subscriptions = monthSubs.take(2),
            dueCount = monthSubs.size,
            dueTotalMinor = upcomingSubTotal,
            tomorrowCount = monthSubs.count {
                it.nextDueEpochDay == tomorrowEpoch
            },
            negativeCount = accountList.count { it.balanceMinor < 0 },
            debtTotalMinor = accountList.filter { it.balanceMinor < 0 }
                .sumOf { -it.balanceMinor },
            quickAmounts = quickAmounts
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OverviewUiState(
            monthLabel = "${yearMonth.monthValue}月",
            daysLeftInMonth = daysLeftInMonth(today),
            weekDays = (0L..6L).map { offset ->
                WeekExpenseDay(weekStartDate.plusDays(offset), 0L)
            }
        )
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
