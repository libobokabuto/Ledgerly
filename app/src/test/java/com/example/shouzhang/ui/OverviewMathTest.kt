package com.example.shouzhang.ui

import com.example.shouzhang.data.local.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class OverviewMathTest {
    private val utc = ZoneId.of("UTC")
    private val shanghai = ZoneId.of("Asia/Shanghai")

    private fun tx(
        type: String,
        amountMinor: Long,
        occurredAt: Long
    ): TransactionEntity = TransactionEntity(
        type = type,
        amountMinor = amountMinor,
        amountBaseMinor = amountMinor,
        accountId = 1,
        categoryId = 1,
        occurredAt = occurredAt
    )

    private fun money(minor: Long): String {
        val sign = if (minor < 0) "-" else ""
        val abs = kotlin.math.abs(minor)
        return "$sign¥${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }

    @Test
    fun daysLeftIncludesToday() {
        assertEquals(16, daysLeftInMonth(LocalDate.of(2026, 12, 16)))
        assertEquals(1, daysLeftInMonth(LocalDate.of(2026, 12, 31)))
        assertEquals(1, daysLeftInMonth(LocalDate.of(2026, 2, 28)))
        assertEquals(29, daysLeftInMonth(LocalDate.of(2028, 2, 1)))
    }

    @Test
    fun dailySpendableRoundsDownAndNeverGoesNegative() {
        assertEquals(16_046L, dailySpendableMinor(256_740L, 16))
        assertEquals(0L, dailySpendableMinor(1L, 16))
        assertEquals(0L, dailySpendableMinor(-500L, 10))
        assertEquals(0L, dailySpendableMinor(10_000L, 0))
        assertEquals(10_000L, dailySpendableMinor(10_000L, 1))
    }

    @Test
    fun weeklyExpensesGroupByLocalDateAndIgnoreIncome() {
        val weekStart = LocalDate.of(2026, 12, 14)
        val transactions = listOf(
            // 12-14 01:00 in Shanghai, still 12-13 in UTC.
            tx("EXPENSE", 1_200, Instant.parse("2026-12-13T17:00:00Z").toEpochMilli()),
            tx("EXPENSE", 500, Instant.parse("2026-12-15T04:00:00Z").toEpochMilli()),
            tx("INCOME", 9_999, Instant.parse("2026-12-16T04:00:00Z").toEpochMilli()),
            tx("EXPENSE", 700, Instant.parse("2026-12-20T15:00:00Z").toEpochMilli()),
            // 12-21 01:00 in Shanghai -> outside this week.
            tx("EXPENSE", 300, Instant.parse("2026-12-20T17:00:00Z").toEpochMilli())
        )
        val days = weeklyExpenseDays(transactions, weekStart, shanghai)
        assertEquals(7, days.size)
        assertEquals((14..20).map { LocalDate.of(2026, 12, it) }, days.map { it.date })
        assertEquals(listOf(1_200L, 500L, 0L, 0L, 0L, 0L, 700L), days.map { it.amountMinor })
    }

    @Test
    fun expenseInDateRangeIsInclusiveAndIgnoresIncome() {
        val transactions = listOf(
            tx("EXPENSE", 100, Instant.parse("2026-12-09T23:59:59Z").toEpochMilli()),
            tx("EXPENSE", 200, Instant.parse("2026-12-10T00:00:00Z").toEpochMilli()),
            tx("EXPENSE", 300, Instant.parse("2026-12-16T23:59:59Z").toEpochMilli()),
            tx("EXPENSE", 400, Instant.parse("2026-12-17T00:00:00Z").toEpochMilli()),
            tx("INCOME", 5_000, Instant.parse("2026-12-12T12:00:00Z").toEpochMilli())
        )
        assertEquals(
            500L,
            expenseInDateRange(
                transactions,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 16),
                utc
            )
        )
    }

    @Test
    fun samePeriodChangePercentNeedsBaseline() {
        assertEquals(-46, samePeriodChangePercent(43_260L, 80_000L))
        assertEquals(100, samePeriodChangePercent(80_000L, 40_000L))
        assertEquals(-100, samePeriodChangePercent(0L, 1_000L))
        assertEquals(0, samePeriodChangePercent(5_000L, 5_000L))
        assertNull(samePeriodChangePercent(1_000L, 0L))
    }

    @Test
    fun fullInsightsUseRealLocalInputs() {
        val insights = buildOverviewInsights(
            budgetMinor = 300_000L,
            monthExpenseMinor = 43_260L,
            monthToDateExpenseMinor = 43_260L,
            previousMonthSamePeriodMinor = 80_000L,
            daysLeft = 16,
            upcomingSubCount = 3,
            upcomingSubTotalMinor = 13_900L,
            money = ::money
        )
        assertEquals(3, insights.size)
        assertEquals(InsightTone.Budget, insights[0].tone)
        assertEquals("预算还剩 ¥2567.40", insights[0].title)
        assertEquals("本月还有 16 天 · 每天可花 ¥160.46", insights[0].body)
        assertEquals(InsightTone.Comparison, insights[1].tone)
        assertEquals("比上月同期少花 ¥367.40", insights[1].title)
        assertEquals(
            "上月同期 ¥800.00 · 本月同期 ¥432.60 · 少 46%",
            insights[1].body
        )
        assertEquals(InsightTone.Fixed, insights[2].tone)
        assertEquals("本月固定待扣 ¥139.00", insights[2].title)
        assertEquals("共 3 笔周期账单 · 今天至月底", insights[2].body)
    }

    @Test
    fun overBudgetShowsOverspendWithoutInventingDailyAllowance() {
        val insights = buildOverviewInsights(
            budgetMinor = 10_000L,
            monthExpenseMinor = 15_000L,
            monthToDateExpenseMinor = 15_000L,
            previousMonthSamePeriodMinor = 0L,
            daysLeft = 10,
            upcomingSubCount = 0,
            upcomingSubTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, insights.size)
        assertEquals("本月已超支 ¥50.00", insights[0].title)
        assertEquals("已花 ¥150.00 / 预算 ¥100.00", insights[0].body)
        assertTrue(insights.none { it.body.contains("每天可花") })
        assertEquals(0L, dailySpendableMinor(-5_000L, 10))
    }

    @Test
    fun insufficientDataProducesNoInsights() {
        val insights = buildOverviewInsights(
            budgetMinor = 0L,
            monthExpenseMinor = 5_000L,
            monthToDateExpenseMinor = 5_000L,
            previousMonthSamePeriodMinor = 0L,
            daysLeft = 16,
            upcomingSubCount = 0,
            upcomingSubTotalMinor = 0L,
            money = ::money
        )
        assertTrue(insights.isEmpty())
    }

    @Test
    fun comparisonHandlesMoreAndEqual() {
        val more = buildOverviewInsights(
            budgetMinor = 0L,
            monthExpenseMinor = 10_000L,
            monthToDateExpenseMinor = 10_000L,
            previousMonthSamePeriodMinor = 5_000L,
            daysLeft = 16,
            upcomingSubCount = 0,
            upcomingSubTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, more.size)
        assertEquals("比上月同期多花 ¥50.00", more[0].title)
        assertTrue(more[0].body.contains("· 多 100%"))

        val equal = buildOverviewInsights(
            budgetMinor = 0L,
            monthExpenseMinor = 5_000L,
            monthToDateExpenseMinor = 5_000L,
            previousMonthSamePeriodMinor = 5_000L,
            daysLeft = 16,
            upcomingSubCount = 0,
            upcomingSubTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, equal.size)
        assertEquals("与上月同期持平", equal[0].title)
        assertEquals("上月同期与本月同期均为 ¥50.00", equal[0].body)
    }
}
