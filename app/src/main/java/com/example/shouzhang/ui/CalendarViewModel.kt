package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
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

data class CalendarUiState(
    val month: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val monthExpenseMinor: Long = 0,
    val monthIncomeMinor: Long = 0,
    val dailyExpense: Map<LocalDate, Long> = emptyMap(),
    val dueDates: Set<LocalDate> = emptySet(),
    val dayTransactions: List<TransactionWithDetails> = emptyList(),
    val dayExpenseMinor: Long = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))
    private val zone = ZoneId.systemDefault()

    private val month = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow(LocalDate.now())

    private val monthTransactions = month.flatMapLatest { ym ->
        repository.observeDetailsBetween(startOf(ym), startOf(ym.plusMonths(1)))
    }

    val uiState = combine(
        month,
        selectedDate,
        monthTransactions,
        repository.subscriptions
    ) { ym, selected, transactions, subscriptions ->
        val dailyExpense = transactions
            .filter { it.transaction.type == "EXPENSE" }
            .groupBy { localDate(it.transaction.occurredAt) }
            .mapValues { (_, items) -> items.sumOf { it.transaction.amountBaseMinor } }

        val selectedItems = transactions.filter {
            localDate(it.transaction.occurredAt) == selected
        }

        val dueDates = subscriptions
            .map { LocalDate.ofEpochDay(it.nextDueEpochDay) }
            .filter { YearMonth.from(it) == ym }
            .toSet()

        CalendarUiState(
            month = ym,
            selectedDate = selected,
            monthExpenseMinor = transactions
                .filter { it.transaction.type == "EXPENSE" }
                .sumOf { it.transaction.amountBaseMinor },
            monthIncomeMinor = transactions
                .filter { it.transaction.type == "INCOME" }
                .sumOf { it.transaction.amountBaseMinor },
            dailyExpense = dailyExpense,
            dueDates = dueDates,
            dayTransactions = selectedItems,
            dayExpenseMinor = selectedItems
                .filter { it.transaction.type == "EXPENSE" }
                .sumOf { it.transaction.amountBaseMinor }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CalendarUiState()
    )

    fun previousMonth() {
        val target = month.value.minusMonths(1)
        month.value = target
        selectedDate.value = defaultSelected(target)
    }

    fun nextMonth() {
        val target = month.value.plusMonths(1)
        month.value = target
        selectedDate.value = defaultSelected(target)
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    private fun defaultSelected(target: YearMonth): LocalDate {
        val today = LocalDate.now()
        return if (YearMonth.from(today) == target) today else target.atDay(1)
    }

    private fun startOf(ym: YearMonth): Long =
        ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

    private fun localDate(epochMillis: Long): LocalDate =
        java.time.Instant.ofEpochMilli(epochMillis)
            .atZone(zone)
            .toLocalDate()
}
