package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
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
    val amountMinor: Long
)

data class MonthBar(
    val label: String,
    val expenseMinor: Long,
    val incomeMinor: Long
)

data class ReportUiState(
    val mode: ReportMode = ReportMode.Month,
    val title: String = "",
    val expenseMinor: Long = 0,
    val incomeMinor: Long = 0,
    val balanceMinor: Long = 0,
    val transactionCount: Int = 0,
    val dailyAverageMinor: Long = 0,
    val previousExpenseMinor: Long = 0,
    val budgetMinor: Long = 0,
    val categories: List<CategorySlice> = emptyList(),
    val merchants: List<MerchantRow> = emptyList(),
    val months: List<MonthBar> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))
    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.now()

    private val mode = MutableStateFlow(ReportMode.Month)
    private val month = MutableStateFlow(YearMonth.now())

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

    private val rangeDetails = range.flatMapLatest { (start, end) ->
        repository.observeDetailsBetween(startOf(start), startOf(end))
    }

    private val trendTransactions = trendRange.flatMapLatest { (start, end) ->
        repository.observeMonth(startOf(start), startOf(end))
    }

    private val budget = month.flatMapLatest { ym ->
        repository.observeBudget(ym.toString())
    }

    val uiState = combine(
        mode,
        month,
        rangeDetails,
        trendTransactions,
        budget
    ) { currentMode, ym, details, trend, currentBudget ->
        val expense = details
            .filter { it.transaction.type == "EXPENSE" }
            .sumOf { it.transaction.amountBaseMinor }
        val income = details
            .filter { it.transaction.type == "INCOME" }
            .sumOf { it.transaction.amountBaseMinor }

        val expenseDetails = details.filter { it.transaction.type == "EXPENSE" }
        val dailyBase = if (currentMode == ReportMode.Month) {
            if (YearMonth.from(today) == ym) today.dayOfMonth else ym.lengthOfMonth()
        } else {
            if (today.year == ym.year) today.dayOfYear else 365
        }

        val previousExpense = if (currentMode == ReportMode.Month) {
            val previous = ym.minusMonths(1)
            trend.filter {
                YearMonth.from(localDate(it.occurredAt)) == previous &&
                    it.type == "EXPENSE"
            }.sumOf { it.amountBaseMinor }
        } else {
            0L
        }

        val categories = expenseDetails
            .groupBy { it.categoryName ?: "未分类" }
            .map { (name, items) ->
                CategorySlice(
                    name = name,
                    colorHex = items.firstOrNull()?.categoryColor ?: "#A5A7AE",
                    amountMinor = items.sumOf { it.transaction.amountBaseMinor }
                )
            }
            .sortedByDescending { it.amountMinor }

        val merchants = expenseDetails
            .groupBy { it.transaction.note.ifBlank { it.categoryName ?: "未分类" } }
            .map { (name, items) ->
                MerchantRow(
                    name = name,
                    count = items.size,
                    amountMinor = items.sumOf { it.transaction.amountBaseMinor }
                )
            }
            .sortedByDescending { it.amountMinor }
            .take(3)

        val monthTotals = trend.groupBy { YearMonth.from(localDate(it.occurredAt)) }
            .mapValues { (_, items) ->
                items.filter { it.type == "EXPENSE" }.sumOf { it.amountBaseMinor } to
                    items.filter { it.type == "INCOME" }.sumOf { it.amountBaseMinor }
            }

        val months = if (currentMode == ReportMode.Month) {
            (5 downTo 0).map { offset ->
                val item = ym.minusMonths(offset.toLong())
                val totals = monthTotals[item] ?: (0L to 0L)
                MonthBar(
                    label = "${item.monthValue}月",
                    expenseMinor = totals.first,
                    incomeMinor = totals.second
                )
            }
        } else {
            (1..12).map { m ->
                val item = YearMonth.of(ym.year, m)
                val totals = monthTotals[item] ?: (0L to 0L)
                MonthBar(
                    label = "${m}月",
                    expenseMinor = totals.first,
                    incomeMinor = totals.second
                )
            }
        }

        ReportUiState(
            mode = currentMode,
            title = if (currentMode == ReportMode.Month) "${ym.monthValue}月" else "${ym.year}年",
            expenseMinor = expense,
            incomeMinor = income,
            balanceMinor = income - expense,
            transactionCount = expenseDetails.size,
            dailyAverageMinor = if (dailyBase > 0) expense / dailyBase else 0,
            previousExpenseMinor = previousExpense,
            budgetMinor = currentBudget?.amountMinor ?: 0,
            categories = categories,
            merchants = merchants,
            months = months
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReportUiState(title = "${YearMonth.now().monthValue}月")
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

    private fun localDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
}
