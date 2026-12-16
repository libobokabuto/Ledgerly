package com.example.shouzhang.ui

import com.example.shouzhang.data.local.TransactionEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs
import kotlin.math.roundToInt

/** One day of the current week in the overview bar chart. */
data class WeekExpenseDay(
    val date: LocalDate,
    val amountMinor: Long
)

enum class InsightTone { Budget, Comparison, Fixed }

/** A factual, locally calculated overview insight. No network or AI involved. */
data class OverviewInsight(
    val tone: InsightTone,
    val title: String,
    val body: String
)

/** Monday of the week containing [today]. */
fun startOfWeek(today: LocalDate): LocalDate =
    today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun endOfMonth(today: LocalDate): LocalDate = YearMonth.from(today).atEndOfMonth()

/** Days left in the current month, including today (always >= 1). */
fun daysLeftInMonth(today: LocalDate): Int =
    ChronoUnit.DAYS.between(today, endOfMonth(today)).toInt() + 1

/**
 * Daily spendable amount = remaining budget divided by the remaining days
 * (today included), rounded down so the plan never overspends on paper.
 */
fun dailySpendableMinor(remainingBudgetMinor: Long, daysLeft: Int): Long =
    if (remainingBudgetMinor <= 0L || daysLeft <= 0) 0L else remainingBudgetMinor / daysLeft

/** Expenses summed by local transaction date for Monday..Sunday of [weekStart]'s week. */
fun weeklyExpenseDays(
    transactions: List<TransactionEntity>,
    weekStart: LocalDate,
    zone: ZoneId
): List<WeekExpenseDay> {
    val totals = transactions.asSequence()
        .filter { it.type == "EXPENSE" }
        .groupBy { Instant.ofEpochMilli(it.occurredAt).atZone(zone).toLocalDate() }
        .mapValues { (_, items) -> items.sumOf { it.amountBaseMinor } }
    return (0L..6L).map { offset ->
        val date = weekStart.plusDays(offset)
        WeekExpenseDay(date, totals[date] ?: 0L)
    }
}

/** Expense total for transactions whose local date is within [startInclusive]..[endInclusive]. */
fun expenseInDateRange(
    transactions: List<TransactionEntity>,
    startInclusive: LocalDate,
    endInclusive: LocalDate,
    zone: ZoneId
): Long = transactions.asSequence()
    .filter { it.type == "EXPENSE" }
    .filter {
        val date = Instant.ofEpochMilli(it.occurredAt).atZone(zone).toLocalDate()
        !date.isBefore(startInclusive) && !date.isAfter(endInclusive)
    }
    .sumOf { it.amountBaseMinor }

/** Signed percentage change vs. the previous period; null when there is no baseline. */
fun samePeriodChangePercent(currentMinor: Long, previousMinor: Long): Int? {
    if (previousMinor <= 0L) return null
    return (((currentMinor - previousMinor) * 100.0) / previousMinor).roundToInt()
}

/**
 * Build 1–3 local insights. Each item is derived from real local values; when the
 * inputs do not support a conclusion that item is omitted instead of invented.
 */
fun buildOverviewInsights(
    budgetMinor: Long,
    monthExpenseMinor: Long,
    monthToDateExpenseMinor: Long,
    previousMonthSamePeriodMinor: Long,
    daysLeft: Int,
    upcomingSubCount: Int,
    upcomingSubTotalMinor: Long,
    money: (Long) -> String
): List<OverviewInsight> {
    val insights = mutableListOf<OverviewInsight>()

    if (budgetMinor > 0L) {
        val remaining = budgetMinor - monthExpenseMinor
        if (remaining >= 0L) {
            val daily = dailySpendableMinor(remaining, daysLeft)
            insights += OverviewInsight(
                tone = InsightTone.Budget,
                title = "预算还剩 ${money(remaining)}",
                body = "本月还有 $daysLeft 天 · 每天可花 ${money(daily)}"
            )
        } else {
            insights += OverviewInsight(
                tone = InsightTone.Budget,
                title = "本月已超支 ${money(-remaining)}",
                body = "已花 ${money(monthExpenseMinor)} / 预算 ${money(budgetMinor)}"
            )
        }
    }

    if (previousMonthSamePeriodMinor > 0L) {
        val diff = monthToDateExpenseMinor - previousMonthSamePeriodMinor
        val percent = samePeriodChangePercent(
            monthToDateExpenseMinor,
            previousMonthSamePeriodMinor
        )?.let { abs(it) }
        val percentText = percent?.let { " · ${if (diff < 0) "少" else "多"} $it%" } ?: ""
        when {
            diff < 0 -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "比上月同期少花 ${money(-diff)}",
                body = "上月同期 ${money(previousMonthSamePeriodMinor)} · " +
                    "本月同期 ${money(monthToDateExpenseMinor)}$percentText"
            )
            diff > 0 -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "比上月同期多花 ${money(diff)}",
                body = "上月同期 ${money(previousMonthSamePeriodMinor)} · " +
                    "本月同期 ${money(monthToDateExpenseMinor)}$percentText"
            )
            else -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "与上月同期持平",
                body = "上月同期与本月同期均为 ${money(monthToDateExpenseMinor)}"
            )
        }
    }

    if (upcomingSubCount > 0) {
        insights += OverviewInsight(
            tone = InsightTone.Fixed,
            title = "本月固定待扣 ${money(upcomingSubTotalMinor)}",
            body = "共 $upcomingSubCount 笔周期账单 · 今天至月底"
        )
    }

    return insights
}
