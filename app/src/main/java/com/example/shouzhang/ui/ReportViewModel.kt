package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.BudgetEntity
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class ReportMode { Month, Year }

data class CategorySlice(
    val name: String,
    val colorHex: String,
    val amountMinor: Long
)

data class MerchantRow(
    val name: String,
    val count: Int,
    val amountMinor: Long,
    val categoryName: String? = null,
    val categoryColor: String? = null
)

data class MonthBar(
    val label: String,
    val yearMonth: YearMonth,
    val expenseMinor: Long,
    val incomeMinor: Long,
    val forecastExpenseMinor: Long = 0L
)

data class ReportUiState(
    val mode: ReportMode = ReportMode.Month,
    val year: Int = LocalDate.now().year,
    val title: String = "",
    val isCurrentPeriod: Boolean = false,
    val isCurrentMonth: Boolean = false,
    val expenseMinor: Long = 0,
    val incomeMinor: Long = 0,
    val balanceMinor: Long = 0,
    val transactionCount: Int = 0,
    val averageMinor: Long = 0,
    val comparison: ExpenseComparison? = null,
    val budgetMinor: Long = 0,
    val budgetRemainingMinor: Long = 0,
    val dailySpendableMinor: Long = 0,
    val daysLeftInMonth: Int = 0,
    val upcomingSubCount: Int = 0,
    val upcomingTotalMinor: Long = 0,
    val categories: List<CategorySlice> = emptyList(),
    val merchants: List<MerchantRow> = emptyList(),
    val months: List<MonthBar> = emptyList()
)

private data class ReportInputs(
    val mode: ReportMode,
    val selectedMonth: YearMonth,
    val details: List<TransactionWithDetails>,
    val trendTransactions: List<TransactionEntity>,
    val previousPeriodTransactions: List<TransactionEntity>
)

private data class ReportBudgetInputs(
    val inputs: ReportInputs,
    val budget: BudgetEntity?
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))
    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.now()
    private val currentMonth = YearMonth.from(today)

    private val mode = MutableStateFlow(ReportMode.Month)
    private val month = MutableStateFlow(currentMonth)

    private val range = combine(mode, month) { currentMode, ym ->
        if (currentMode == ReportMode.Month) {
            ym to ym.plusMonths(1)
        } else {
            YearMonth.of(ym.year, 1) to YearMonth.of(ym.year + 1, 1)
        }
    }

    private val trendRange = combine(mode, month) { currentMode, ym ->
        if (currentMode == ReportMode.Month) {
            ym.minusMonths(5) to ym.plusMonths(1)
        } else {
            YearMonth.of(ym.year, 1) to YearMonth.of(ym.year + 1, 1)
        }
    }

    // Previous month / year is loaded separately so the current view can show a
    // same-period comparison even when its baseline lies outside the trend window.
    private val comparisonRange = combine(mode, month) { currentMode, ym ->
        if (currentMode == ReportMode.Month) {
            val previous = ym.minusMonths(1)
            previous to previous.plusMonths(1)
        } else {
            val previousYear = ym.year - 1
            YearMonth.of(previousYear, 1) to YearMonth.of(previousYear + 1, 1)
        }
    }

    private val rangeDetails = range.flatMapLatest { (start, end) ->
        repository.observeDetailsBetween(startOf(start), startOf(end))
    }

    private val trendTransactions = trendRange.flatMapLatest { (start, end) ->
        repository.observeMonth(startOf(start), startOf(end))
    }

    private val previousPeriodTransactions = comparisonRange.flatMapLatest { (start, end) ->
        repository.observeMonth(startOf(start), startOf(end))
    }

    private val budget = month.flatMapLatest { ym ->
        repository.observeBudget(ym.toString())
    }

    private val inputs = combine(
        mode,
        month,
        rangeDetails,
        trendTransactions,
        previousPeriodTransactions
    ) { currentMode, selectedMonth, details, trend, previous ->
        ReportInputs(
            mode = currentMode,
            selectedMonth = selectedMonth,
            details = details,
            trendTransactions = trend,
            previousPeriodTransactions = previous
        )
    }

    private val inputsWithBudget = combine(inputs, budget) { current, currentBudget ->
        ReportBudgetInputs(current, currentBudget)
    }

    val uiState = combine(
        inputsWithBudget,
        repository.subscriptions
    ) { reportInputs, subscriptions ->
        val current = reportInputs.inputs
        val currentMode = current.mode
        val ym = current.selectedMonth
        val details = current.details
        val isMonthMode = currentMode == ReportMode.Month
        val isCurrentMonth = isMonthMode && ym == currentMonth
        val isCurrentPeriod = if (isMonthMode) {
            ym == currentMonth
        } else {
            ym.year == today.year
        }

        val expenseDetails = details.filter { it.transaction.type == "EXPENSE" }
        val expense = expenseDetails.sumOf { it.transaction.amountBaseMinor }
        val income = details
            .filter { it.transaction.type == "INCOME" }
            .sumOf { it.transaction.amountBaseMinor }

        val budgetMinor = if (isMonthMode) {
            reportInputs.budget?.amountMinor ?: 0L
        } else {
            0L
        }
        val remainingBudget = budgetMinor - expense
        val daysLeft = if (isCurrentMonth) daysLeftInMonth(today) else 0
        val dailySpendable = if (isCurrentMonth) {
            dailySpendableMinor(remainingBudget, daysLeft)
        } else {
            0L
        }

        val average = if (isMonthMode) {
            val days = if (isCurrentMonth) today.dayOfMonth else ym.lengthOfMonth()
            if (days > 0) expense / days else 0L
        } else {
            val months = if (isCurrentPeriod) today.monthValue else 12
            if (months > 0) expense / months else 0L
        }

        val comparison = buildExpenseComparison(
            mode = currentMode,
            selectedMonth = ym,
            today = today,
            currentTransactions = details.map { it.transaction },
            previousPeriodTransactions = current.previousPeriodTransactions,
            zone = zone
        )

        val remainingSubscriptions = currentMonthRemainingSubscriptions(
            subscriptions = subscriptions,
            today = today
        )

        ReportUiState(
            mode = currentMode,
            year = ym.year,
            title = if (isMonthMode) "${ym.monthValue}月" else "${ym.year}年",
            isCurrentPeriod = isCurrentPeriod,
            isCurrentMonth = isCurrentMonth,
            expenseMinor = expense,
            incomeMinor = income,
            balanceMinor = income - expense,
            transactionCount = expenseDetails.size,
            averageMinor = average,
            comparison = comparison,
            budgetMinor = budgetMinor,
            budgetRemainingMinor = remainingBudget,
            dailySpendableMinor = dailySpendable,
            daysLeftInMonth = daysLeft,
            upcomingSubCount = remainingSubscriptions.size,
            upcomingTotalMinor = remainingSubscriptions.sumOf { it.amountMinor },
            categories = reportCategorySlices(details),
            merchants = reportMerchantRows(details),
            months = buildReportMonthBars(
                mode = currentMode,
                selectedMonth = ym,
                today = today,
                trendTransactions = current.trendTransactions,
                activeSubscriptions = subscriptions,
                zone = zone
            )
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReportUiState(
            year = currentMonth.year,
            title = "${currentMonth.monthValue}月"
        )
    )

    fun setMode(newMode: ReportMode) {
        mode.value = newMode
    }

    fun previous() {
        month.value = if (mode.value == ReportMode.Month) {
            month.value.minusMonths(1)
        } else {
            month.value.minusYears(1)
        }
    }

    fun next() {
        month.value = if (mode.value == ReportMode.Month) {
            month.value.plusMonths(1)
        } else {
            month.value.plusYears(1)
        }
    }

    private fun startOf(ym: YearMonth): Long =
        ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
}
