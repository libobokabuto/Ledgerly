package com.example.shouzhang.ui

import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.abs

/** Expense comparison against the previous month / year. Built only from local rows. */
data class ExpenseComparison(
    val currentMinor: Long,
    val previousMinor: Long,
    val periodLabel: String,
    val basisLabel: String
)

private fun localDate(epochMillis: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

/**
 * Category totals for the selected period. Expense rows are grouped by category name and
 * ordered by amount. When there are more than six groups, the first five are kept and the
 * rest are merged into "其他" so the donut stays readable.
 */
fun reportCategorySlices(
    details: List<TransactionWithDetails>,
    limit: Int = 5
): List<CategorySlice> {
    val expenses = details.filter { it.transaction.type == "EXPENSE" }
    val slices = expenses
        .groupBy { it.categoryName ?: "未分类" }
        .map { (name, items) ->
            CategorySlice(
                name = name,
                colorHex = items.firstOrNull { !it.categoryColor.isNullOrBlank() }?.categoryColor
                    ?: "#929CAB",
                amountMinor = items.sumOf { it.transaction.amountBaseMinor }
            )
        }
        .sortedWith(compareByDescending<CategorySlice> { it.amountMinor }.thenBy { it.name })

    val visible = limit.coerceAtLeast(1)
    if (slices.size <= visible + 1) return slices
    val top = slices.take(visible)
    // A real category can already be called "其他"; keep the merged bucket distinct.
    val mergedName = if (top.any { it.name == "其他" }) "其余" else "其他"
    return slices.take(visible) + CategorySlice(
        name = mergedName,
        colorHex = "#929CAB",
        amountMinor = slices.drop(visible).sumOf { it.amountMinor }
    )
}

private fun merchantName(item: TransactionWithDetails): String {
    val merchant = item.transaction.merchant?.trim().orEmpty()
    if (merchant.isNotEmpty()) return merchant
    val note = item.transaction.note.trim()
    if (note.isNotEmpty()) return note
    val category = item.categoryName?.trim().orEmpty()
    return category.ifEmpty { "未分类" }
}

/** Merchant ranking built from real expense rows; the human merchant field wins over the note. */
fun reportMerchantRows(
    details: List<TransactionWithDetails>,
    limit: Int = 5
): List<MerchantRow> {
    val expenses = details.filter { it.transaction.type == "EXPENSE" }
    return expenses
        .groupBy(::merchantName)
        .map { (name, items) ->
            MerchantRow(
                name = name,
                count = items.size,
                amountMinor = items.sumOf { it.transaction.amountBaseMinor },
                categoryName = items.firstNotNullOfOrNull { it.categoryName },
                categoryColor = items.firstNotNullOfOrNull { it.categoryColor }
            )
        }
        .sortedWith(
            compareByDescending<MerchantRow> { it.amountMinor }
                .thenByDescending { it.count }
                .thenBy { it.name }
        )
        .take(limit.coerceAtLeast(1))
}

/**
 * Expense comparison for the selected period.
 *
 * - Current month: month-to-date vs. the previous month's 1st through the same day
 *   (clamped to the previous month's length), matching OverviewMath.
 * - Completed month: full selected month vs. the full previous month.
 * - Current year: year-to-date vs. the previous year's 1st through the same date.
 * - Completed year: full selected year vs. the full previous year.
 *
 * Returns null when the previous comparison period has no expense data, when the selected
 * period is in the future, or when there is no baseline to compare against.
 */
fun buildExpenseComparison(
    mode: ReportMode,
    selectedMonth: YearMonth,
    today: LocalDate,
    currentTransactions: List<TransactionEntity>,
    previousPeriodTransactions: List<TransactionEntity>,
    zone: ZoneId
): ExpenseComparison? {
    if (mode == ReportMode.Month) {
        val currentMonth = YearMonth.from(today)
        if (selectedMonth > currentMonth) return null
        val previousMonth = selectedMonth.minusMonths(1)
        val isCurrent = selectedMonth == currentMonth
        val currentEnd = if (isCurrent) today else selectedMonth.atEndOfMonth()
        val previousEnd = if (isCurrent) {
            previousMonth.atDay(minOf(today.dayOfMonth, previousMonth.lengthOfMonth()))
        } else {
            previousMonth.atEndOfMonth()
        }
        val current = expenseInDateRange(
            currentTransactions,
            selectedMonth.atDay(1),
            currentEnd,
            zone
        )
        val previous = expenseInDateRange(
            previousPeriodTransactions,
            previousMonth.atDay(1),
            previousEnd,
            zone
        )
        if (previous <= 0L) return null
        val basis = if (isCurrent) {
            "口径：${selectedMonth.year}年${selectedMonth.monthValue}月1–${currentEnd.dayOfMonth}日 vs " +
                "${previousMonth.year}年${previousMonth.monthValue}月1–${previousEnd.dayOfMonth}日"
        } else {
            "口径：${selectedMonth.year}年${selectedMonth.monthValue}月全月 vs " +
                "${previousMonth.year}年${previousMonth.monthValue}月全月"
        }
        return ExpenseComparison(
            currentMinor = current,
            previousMinor = previous,
            periodLabel = if (isCurrent) "上月同期" else "上月",
            basisLabel = basis
        )
    }

    val currentYear = today.year
    if (selectedMonth.year > currentYear) return null
    val previousYear = selectedMonth.year - 1
    val isCurrentYear = selectedMonth.year == currentYear
    val currentEnd = if (isCurrentYear) today else LocalDate.of(selectedMonth.year, 12, 31)
    val previousEnd = if (isCurrentYear) {
        val previousMonth = YearMonth.of(previousYear, today.monthValue)
        previousMonth.atDay(minOf(today.dayOfMonth, previousMonth.lengthOfMonth()))
    } else {
        LocalDate.of(previousYear, 12, 31)
    }
    val current = expenseInDateRange(
        currentTransactions,
        LocalDate.of(selectedMonth.year, 1, 1),
        currentEnd,
        zone
    )
    val previous = expenseInDateRange(
        previousPeriodTransactions,
        LocalDate.of(previousYear, 1, 1),
        previousEnd,
        zone
    )
    if (previous <= 0L) return null
    val basis = if (isCurrentYear) {
        "口径：${selectedMonth.year}年1月1日–${currentEnd.monthValue}月${currentEnd.dayOfMonth}日 vs " +
            "${previousYear}年1月1日–${previousEnd.monthValue}月${previousEnd.dayOfMonth}日"
    } else {
        "口径：${selectedMonth.year}年全年 vs ${previousYear}年全年"
    }
    return ExpenseComparison(
        currentMinor = current,
        previousMinor = previous,
        periodLabel = if (isCurrentYear) "去年同期" else "去年",
        basisLabel = basis
    )
}

/**
 * Active subscriptions whose next due date falls between today and the end of the current
 * month. This is the Overview "本月剩余待扣" window; it is also the forecast shown on the
 * current month bar.
 */
fun currentMonthRemainingSubscriptions(
    subscriptions: List<SubscriptionEntity>,
    today: LocalDate
): List<SubscriptionEntity> {
    val month = YearMonth.from(today)
    val todayEpoch = today.toEpochDay()
    return subscriptions.filter {
        it.isActive &&
            it.nextDueEpochDay >= todayEpoch &&
            YearMonth.from(LocalDate.ofEpochDay(it.nextDueEpochDay)) == month
    }
}

/**
 * Build the month bars. Month mode shows the selected month plus the previous five;
 * year mode shows all twelve months of the selected year.
 *
 * A forecast segment is added only when the view contains the actual current month
 * (current month in month mode, or current year in year mode). Its amount is exactly the
 * current-month remaining subscriptions described above.
 */
fun buildReportMonthBars(
    mode: ReportMode,
    selectedMonth: YearMonth,
    today: LocalDate,
    trendTransactions: List<TransactionEntity>,
    activeSubscriptions: List<SubscriptionEntity>,
    zone: ZoneId
): List<MonthBar> {
    val months = if (mode == ReportMode.Month) {
        (5 downTo 0).map { offset -> selectedMonth.minusMonths(offset.toLong()) }
    } else {
        (1..12).map { month -> YearMonth.of(selectedMonth.year, month) }
    }
    val currentMonth = YearMonth.from(today)
    val includesCurrentMonth = when (mode) {
        ReportMode.Month -> selectedMonth == currentMonth
        ReportMode.Year -> selectedMonth.year == today.year
    }
    val forecast = if (includesCurrentMonth) {
        currentMonthRemainingSubscriptions(activeSubscriptions, today)
            .sumOf { it.amountMinor }
    } else {
        0L
    }
    val totals = trendTransactions
        .groupBy { YearMonth.from(localDate(it.occurredAt, zone)) }
        .mapValues { (_, items) ->
            val expense = items.filter { it.type == "EXPENSE" }
                .sumOf { it.amountBaseMinor }
            val income = items.filter { it.type == "INCOME" }
                .sumOf { it.amountBaseMinor }
            expense to income
        }

    return months.map { month ->
        val pair = totals[month] ?: (0L to 0L)
        MonthBar(
            label = "${month.monthValue}月",
            yearMonth = month,
            expenseMinor = pair.first,
            incomeMinor = pair.second,
            forecastExpenseMinor = if (includesCurrentMonth && month == currentMonth) {
                forecast
            } else {
                0L
            }
        )
    }
}

/**
 * Local-only report insights. Only real inputs produce a row; when nothing is available
 * this returns an empty list and the UI shows an empty state. No network, AI or invented
 * saving advice.
 */
fun buildReportInsights(
    mode: ReportMode,
    isCurrentPeriod: Boolean,
    isCurrentMonth: Boolean,
    budgetMinor: Long,
    expenseMinor: Long,
    comparison: ExpenseComparison?,
    daysLeftInMonth: Int,
    upcomingSubCount: Int,
    upcomingTotalMinor: Long,
    money: (Long) -> String
): List<OverviewInsight> {
    val insights = mutableListOf<OverviewInsight>()

    if (mode == ReportMode.Month && isCurrentMonth && budgetMinor > 0L) {
        val remaining = budgetMinor - expenseMinor
        if (remaining >= 0L) {
            val daily = dailySpendableMinor(remaining, daysLeftInMonth)
            insights += OverviewInsight(
                tone = InsightTone.Budget,
                title = "预算还剩 ${money(remaining)}",
                body = "本月还有 $daysLeftInMonth 天 · 每天可花 ${money(daily)}"
            )
        } else {
            insights += OverviewInsight(
                tone = InsightTone.Budget,
                title = "本月已超支 ${money(-remaining)}",
                body = "已花 ${money(expenseMinor)} / 预算 ${money(budgetMinor)}"
            )
        }
    }

    if (comparison != null && comparison.previousMinor > 0L) {
        val diff = comparison.currentMinor - comparison.previousMinor
        val percent = samePeriodChangePercent(
            comparison.currentMinor,
            comparison.previousMinor
        )
        val percentPart = if (diff != 0L && percent != null && abs(percent) > 0) {
            " · ${if (diff < 0L) "少" else "多"} ${abs(percent)}%"
        } else {
            ""
        }
        when {
            diff < 0L -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "比${comparison.periodLabel}少花 ${money(-diff)}",
                body = "对比期 ${money(comparison.previousMinor)} · " +
                    "本期 ${money(comparison.currentMinor)}$percentPart"
            )
            diff > 0L -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "比${comparison.periodLabel}多花 ${money(diff)}",
                body = "对比期 ${money(comparison.previousMinor)} · " +
                    "本期 ${money(comparison.currentMinor)}$percentPart"
            )
            else -> insights += OverviewInsight(
                tone = InsightTone.Comparison,
                title = "与${comparison.periodLabel}持平",
                body = "对比期与本期均为 ${money(comparison.currentMinor)}"
            )
        }
    }

    if (isCurrentPeriod && upcomingSubCount > 0) {
        insights += OverviewInsight(
            tone = InsightTone.Fixed,
            title = "本月固定待扣 ${money(upcomingTotalMinor)}",
            body = "共 $upcomingSubCount 笔周期账单 · 今天至月底"
        )
    }

    return insights
}
