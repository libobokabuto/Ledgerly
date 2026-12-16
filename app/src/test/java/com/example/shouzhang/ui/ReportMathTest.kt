package com.example.shouzhang.ui

import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class ReportMathTest {
    private val utc = ZoneId.of("UTC")
    private val shanghai = ZoneId.of("Asia/Shanghai")

    private fun at(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 12,
        zone: ZoneId = utc
    ): Long = LocalDate.of(year, month, day)
        .atTime(hour, 0)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    private fun tx(
        type: String = "EXPENSE",
        amountMinor: Long,
        year: Int,
        month: Int,
        day: Int,
        note: String = "",
        merchant: String? = null,
        categoryId: Long = 1L,
        zone: ZoneId = utc
    ): TransactionEntity = TransactionEntity(
        type = type,
        amountMinor = amountMinor,
        amountBaseMinor = amountMinor,
        accountId = 1,
        categoryId = categoryId,
        note = note,
        occurredAt = at(year, month, day, zone = zone),
        merchant = merchant
    )

    private fun detail(
        transaction: TransactionEntity,
        categoryName: String? = "餐饮",
        categoryColor: String? = "#E08060"
    ): TransactionWithDetails = TransactionWithDetails(
        transaction = transaction,
        categoryName = categoryName,
        categoryColor = categoryColor,
        accountName = "现金"
    )

    private fun subscription(
        name: String,
        amountMinor: Long,
        due: LocalDate,
        active: Boolean = true
    ): SubscriptionEntity = SubscriptionEntity(
        name = name,
        amountMinor = amountMinor,
        accountId = 1,
        categoryId = 1,
        cycle = "MONTHLY",
        anchorEpochDay = due.toEpochDay(),
        nextDueEpochDay = due.toEpochDay(),
        isActive = active
    )

    private fun money(minor: Long): String {
        val sign = if (minor < 0) "-" else ""
        val abs = kotlin.math.abs(minor)
        return "$sign¥${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }

    @Test
    fun categorySlicesGroupExpensesAndMergeBeyondSixGroups() {
        val details = listOf(
            detail(tx(amountMinor = 10_000, year = 2026, month = 12, day = 1), "餐饮", "#111111"),
            detail(tx(amountMinor = 5_000, year = 2026, month = 12, day = 2), "餐饮", "#111111"),
            detail(tx(amountMinor = 30_000, year = 2026, month = 12, day = 3), "居住", "#222222"),
            detail(tx(amountMinor = 20_000, year = 2026, month = 12, day = 4), "购物", "#333333"),
            detail(tx(amountMinor = 12_000, year = 2026, month = 12, day = 5), "交通", "#444444"),
            detail(tx(amountMinor = 8_000, year = 2026, month = 12, day = 6), "咖啡", "#555555"),
            detail(tx(amountMinor = 6_000, year = 2026, month = 12, day = 7), "娱乐", "#666666"),
            detail(tx(amountMinor = 5_000, year = 2026, month = 12, day = 8), "其他", "#777777"),
            detail(tx(type = "INCOME", amountMinor = 99_999, year = 2026, month = 12, day = 9), "工资")
        )

        val slices = reportCategorySlices(details, limit = 5)

        assertEquals(
            listOf("居住", "购物", "餐饮", "交通", "咖啡", "其他"),
            slices.map { it.name }
        )
        assertEquals(listOf(30_000L, 20_000L, 15_000L, 12_000L, 8_000L, 11_000L), slices.map { it.amountMinor })
        assertEquals(96_000L, slices.sumOf { it.amountMinor })
        assertEquals("#222222", slices.first { it.name == "居住" }.colorHex)
    }

    @Test
    fun mergedCategoryBucketDoesNotDuplicateARealOtherCategory() {
        val details = listOf(
            detail(tx(amountMinor = 70_000, year = 2026, month = 12, day = 1), "其他"),
            detail(tx(amountMinor = 60_000, year = 2026, month = 12, day = 2), "居住"),
            detail(tx(amountMinor = 50_000, year = 2026, month = 12, day = 3), "购物"),
            detail(tx(amountMinor = 40_000, year = 2026, month = 12, day = 4), "餐饮"),
            detail(tx(amountMinor = 30_000, year = 2026, month = 12, day = 5), "交通"),
            detail(tx(amountMinor = 20_000, year = 2026, month = 12, day = 6), "咖啡"),
            detail(tx(amountMinor = 10_000, year = 2026, month = 12, day = 7), "娱乐")
        )

        val slices = reportCategorySlices(details, limit = 5)

        assertEquals(1, slices.count { it.name == "其他" })
        assertEquals(6, slices.size)
        assertEquals("其余", slices.last().name)
        assertEquals(30_000L, slices.last().amountMinor)
    }

    @Test
    fun merchantRowsPreferMerchantFieldAndExcludeIncome() {
        val details = listOf(
            detail(
                tx(amountMinor = 10_000, year = 2026, month = 12, day = 1, note = "美团外卖", merchant = "美团"),
                "餐饮"
            ),
            detail(
                tx(amountMinor = 20_000, year = 2026, month = 12, day = 2, note = "美团买菜", merchant = "美团"),
                "餐饮"
            ),
            detail(
                tx(amountMinor = 5_000, year = 2026, month = 12, day = 3, note = "Dinner"),
                "餐饮"
            ),
            detail(
                tx(amountMinor = 3_000, year = 2026, month = 12, day = 4, note = ""),
                "交通"
            ),
            detail(
                tx(type = "INCOME", amountMinor = 99_999, year = 2026, month = 12, day = 5, note = "工资", merchant = "公司"),
                "工资"
            )
        )

        val rows = reportMerchantRows(details, limit = 5)

        assertEquals(listOf("美团", "Dinner", "交通"), rows.map { it.name })
        assertEquals(listOf(2, 1, 1), rows.map { it.count })
        assertEquals(listOf(30_000L, 5_000L, 3_000L), rows.map { it.amountMinor })
        assertEquals("餐饮", rows.first().categoryName)
        assertEquals("交通", rows.last().categoryName)
    }

    @Test
    fun currentMonthComparisonUsesMonthToDateAndClampsPreviousMonth() {
        val today = LocalDate.of(2026, 3, 16)
        val current = listOf(
            tx(amountMinor = 10_000, year = 2026, month = 3, day = 1),
            tx(amountMinor = 20_000, year = 2026, month = 3, day = 10),
            tx(amountMinor = 30_000, year = 2026, month = 3, day = 16),
            tx(amountMinor = 40_000, year = 2026, month = 3, day = 20), // future-dated
            tx(amountMinor = 50_000, year = 2026, month = 2, day = 28),
            tx(amountMinor = 60_000, year = 2026, month = 4, day = 1)
        )
        val previous = listOf(
            tx(amountMinor = 5_000, year = 2026, month = 2, day = 1),
            tx(amountMinor = 15_000, year = 2026, month = 2, day = 16),
            tx(amountMinor = 30_000, year = 2026, month = 2, day = 17),
            tx(amountMinor = 70_000, year = 2026, month = 1, day = 31),
            tx(amountMinor = 80_000, year = 2026, month = 3, day = 1)
        )

        val comparison = buildExpenseComparison(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 3),
            today = today,
            currentTransactions = current,
            previousPeriodTransactions = previous,
            zone = utc
        )

        requireNotNull(comparison)
        assertEquals(60_000L, comparison.currentMinor)
        assertEquals(20_000L, comparison.previousMinor)
        assertEquals("上月同期", comparison.periodLabel)
        assertEquals("口径：2026年3月1–16日 vs 2026年2月1–16日", comparison.basisLabel)
    }

    @Test
    fun currentMonthComparisonClampsAtEndOfShorterPreviousMonth() {
        val comparison = buildExpenseComparison(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 3),
            today = LocalDate.of(2026, 3, 31),
            currentTransactions = listOf(
                tx(amountMinor = 10_000, year = 2026, month = 3, day = 31)
            ),
            previousPeriodTransactions = listOf(
                tx(amountMinor = 5_000, year = 2026, month = 2, day = 28)
            ),
            zone = utc
        )

        requireNotNull(comparison)
        assertEquals(10_000L, comparison.currentMinor)
        assertEquals(5_000L, comparison.previousMinor)
        assertEquals("口径：2026年3月1–31日 vs 2026年2月1–28日", comparison.basisLabel)
    }

    @Test
    fun completedMonthComparisonUsesFullMonthsAndFutureHasNoComparison() {
        val today = LocalDate.of(2026, 12, 16)
        val comparison = buildExpenseComparison(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 10),
            today = today,
            currentTransactions = listOf(
                tx(amountMinor = 10_000, year = 2026, month = 10, day = 1),
                tx(amountMinor = 20_000, year = 2026, month = 10, day = 31),
                tx(amountMinor = 99_000, year = 2026, month = 11, day = 1)
            ),
            previousPeriodTransactions = listOf(
                tx(amountMinor = 15_000, year = 2026, month = 9, day = 1),
                tx(amountMinor = 35_000, year = 2026, month = 9, day = 30)
            ),
            zone = utc
        )

        requireNotNull(comparison)
        assertEquals(30_000L, comparison.currentMinor)
        assertEquals(50_000L, comparison.previousMinor)
        assertEquals("上月", comparison.periodLabel)
        assertEquals("口径：2026年10月全月 vs 2026年9月全月", comparison.basisLabel)

        assertNull(
            buildExpenseComparison(
                mode = ReportMode.Month,
                selectedMonth = YearMonth.of(2027, 1),
                today = today,
                currentTransactions = emptyList(),
                previousPeriodTransactions = emptyList(),
                zone = utc
            )
        )
        assertNull(
            buildExpenseComparison(
                mode = ReportMode.Month,
                selectedMonth = YearMonth.of(2026, 10),
                today = today,
                currentTransactions = listOf(
                    tx(amountMinor = 10_000, year = 2026, month = 10, day = 1)
                ),
                previousPeriodTransactions = emptyList(),
                zone = utc
            )
        )
    }

    @Test
    fun yearComparisonUsesYearToDateAndFinishedYearsUseFullYear() {
        val today = LocalDate.of(2026, 12, 16)
        val current = listOf(
            tx(amountMinor = 10_000, year = 2026, month = 1, day = 1),
            tx(amountMinor = 20_000, year = 2026, month = 12, day = 16),
            tx(amountMinor = 30_000, year = 2026, month = 12, day = 20),
            tx(amountMinor = 40_000, year = 2025, month = 12, day = 31)
        )
        val previous = listOf(
            tx(amountMinor = 5_000, year = 2025, month = 1, day = 1),
            tx(amountMinor = 15_000, year = 2025, month = 12, day = 16),
            tx(amountMinor = 30_000, year = 2025, month = 12, day = 17),
            tx(amountMinor = 70_000, year = 2026, month = 1, day = 1),
            tx(amountMinor = 20_000, year = 2024, month = 6, day = 1)
        )

        val currentYear = buildExpenseComparison(
            mode = ReportMode.Year,
            selectedMonth = YearMonth.of(2026, 12),
            today = today,
            currentTransactions = current,
            previousPeriodTransactions = previous,
            zone = utc
        )
        requireNotNull(currentYear)
        assertEquals(30_000L, currentYear.currentMinor)
        assertEquals(20_000L, currentYear.previousMinor)
        assertEquals("去年同期", currentYear.periodLabel)
        assertEquals(
            "口径：2026年1月1日–12月16日 vs 2025年1月1日–12月16日",
            currentYear.basisLabel
        )

        val finishedYear = buildExpenseComparison(
            mode = ReportMode.Year,
            selectedMonth = YearMonth.of(2025, 12),
            today = today,
            currentTransactions = current,
            previousPeriodTransactions = previous,
            zone = utc
        )
        requireNotNull(finishedYear)
        assertEquals(40_000L, finishedYear.currentMinor)
        assertEquals(20_000L, finishedYear.previousMinor)
        assertEquals("去年", finishedYear.periodLabel)
        assertEquals("口径：2025年全年 vs 2024年全年", finishedYear.basisLabel)
    }

    @Test
    fun currentMonthRemainingSubscriptionsUseTodayThroughMonthEnd() {
        val today = LocalDate.of(2026, 12, 16)
        val subs = listOf(
            subscription("today", 10_000, today),
            subscription("later", 20_000, LocalDate.of(2026, 12, 20)),
            subscription("next month", 30_000, LocalDate.of(2027, 1, 5)),
            subscription("past", 40_000, LocalDate.of(2026, 12, 15)),
            subscription("inactive", 50_000, LocalDate.of(2026, 12, 18), active = false)
        )

        val remaining = currentMonthRemainingSubscriptions(subs, today)

        assertEquals(listOf("today", "later"), remaining.map { it.name })
        assertEquals(30_000L, remaining.sumOf { it.amountMinor })
    }

    @Test
    fun monthBarsUseSixMonthsAndForecastOnlyForCurrentMonth() {
        val today = LocalDate.of(2026, 12, 16)
        val subs = listOf(
            subscription("Netflix", 2_500, LocalDate.of(2026, 12, 17)),
            subscription("Claude", 9_900, LocalDate.of(2026, 12, 20)),
            subscription("iCloud", 600, LocalDate.of(2027, 1, 5))
        )
        val transactions = listOf(
            tx(amountMinor = 100_000, year = 2026, month = 7, day = 1),
            tx(type = "INCOME", amountMinor = 500_000, year = 2026, month = 7, day = 1),
            tx(amountMinor = 200_000, year = 2026, month = 8, day = 2),
            tx(amountMinor = 300_000, year = 2026, month = 9, day = 3),
            tx(amountMinor = 400_000, year = 2026, month = 10, day = 4),
            tx(amountMinor = 500_000, year = 2026, month = 11, day = 5),
            tx(amountMinor = 43_260, year = 2026, month = 12, day = 16),
            tx(type = "INCOME", amountMinor = 300_000, year = 2026, month = 12, day = 10)
        )

        val bars = buildReportMonthBars(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 12),
            today = today,
            trendTransactions = transactions,
            activeSubscriptions = subs,
            zone = utc
        )

        assertEquals(6, bars.size)
        assertEquals(listOf("7月", "8月", "9月", "10月", "11月", "12月"), bars.map { it.label })
        assertEquals(listOf(0L, 0L, 0L, 0L, 0L, 12_400L), bars.map { it.forecastExpenseMinor })
        assertEquals(43_260L, bars.last().expenseMinor)
        assertEquals(300_000L, bars.last().incomeMinor)

        val yearBars = buildReportMonthBars(
            mode = ReportMode.Year,
            selectedMonth = YearMonth.of(2026, 12),
            today = today,
            trendTransactions = transactions,
            activeSubscriptions = subs,
            zone = utc
        )
        assertEquals(12, yearBars.size)
        assertEquals(12_400L, yearBars.last().forecastExpenseMinor)
        assertEquals(0L, yearBars[10].forecastExpenseMinor)

        val previousMonthBars = buildReportMonthBars(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 11),
            today = today,
            trendTransactions = transactions,
            activeSubscriptions = subs,
            zone = utc
        )
        assertEquals("11月", previousMonthBars.last().label)
        assertTrue(previousMonthBars.all { it.forecastExpenseMinor == 0L })
    }

    @Test
    fun futureMonthBarsNeverAddTodayForecast() {
        val bars = buildReportMonthBars(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2027, 1),
            today = LocalDate.of(2026, 12, 16),
            trendTransactions = listOf(
                tx(amountMinor = 10_000, year = 2026, month = 12, day = 1)
            ),
            activeSubscriptions = listOf(
                subscription("now", 2_500, LocalDate.of(2026, 12, 17))
            ),
            zone = utc
        )

        assertEquals(listOf("8月", "9月", "10月", "11月", "12月", "1月"), bars.map { it.label })
        assertTrue(bars.all { it.forecastExpenseMinor == 0L })
    }

    @Test
    fun monthBarsGroupByLocalTransactionDate() {
        val bars = buildReportMonthBars(
            mode = ReportMode.Month,
            selectedMonth = YearMonth.of(2026, 12),
            today = LocalDate.of(2026, 12, 16),
            trendTransactions = listOf(
                TransactionEntity(
                    type = "EXPENSE",
                    amountMinor = 10_000,
                    amountBaseMinor = 10_000,
                    accountId = 1,
                    categoryId = 1,
                    occurredAt = Instant.parse("2026-11-30T17:00:00Z").toEpochMilli()
                )
            ),
            activeSubscriptions = emptyList(),
            zone = shanghai
        )

        assertEquals(10_000L, bars.last().expenseMinor)
        assertEquals(0L, bars[bars.lastIndex - 1].expenseMinor)
    }

    @Test
    fun reportInsightsUseBudgetComparisonAndFixedSubscriptions() {
        val insights = buildReportInsights(
            mode = ReportMode.Month,
            isCurrentPeriod = true,
            isCurrentMonth = true,
            budgetMinor = 300_000L,
            expenseMinor = 43_260L,
            comparison = ExpenseComparison(
                currentMinor = 43_260L,
                previousMinor = 80_000L,
                periodLabel = "上月同期",
                basisLabel = "basis"
            ),
            daysLeftInMonth = 16,
            upcomingSubCount = 3,
            upcomingTotalMinor = 13_900L,
            money = ::money
        )

        assertEquals(3, insights.size)
        assertEquals("预算还剩 ¥2567.40", insights[0].title)
        assertEquals("本月还有 16 天 · 每天可花 ¥160.46", insights[0].body)
        assertEquals("比上月同期少花 ¥367.40", insights[1].title)
        assertEquals("对比期 ¥800.00 · 本期 ¥432.60 · 少 46%", insights[1].body)
        assertEquals("本月固定待扣 ¥139.00", insights[2].title)
        assertEquals("共 3 笔周期账单 · 今天至月底", insights[2].body)
    }

    @Test
    fun reportInsightsOmitMonthlyBudgetInYearMode() {
        val insights = buildReportInsights(
            mode = ReportMode.Year,
            isCurrentPeriod = true,
            isCurrentMonth = false,
            budgetMinor = 300_000L,
            expenseMinor = 500_000L,
            comparison = ExpenseComparison(
                currentMinor = 500_000L,
                previousMinor = 400_000L,
                periodLabel = "去年同期",
                basisLabel = "basis"
            ),
            daysLeftInMonth = 0,
            upcomingSubCount = 1,
            upcomingTotalMinor = 2_500L,
            money = ::money
        )

        assertEquals(2, insights.size)
        assertEquals("比去年同期多花 ¥1000.00", insights[0].title)
        assertEquals("对比期 ¥4000.00 · 本期 ¥5000.00 · 多 25%", insights[0].body)
        assertEquals("本月固定待扣 ¥25.00", insights[1].title)
        assertTrue(insights.none { it.title.contains("预算还剩") })
    }

    @Test
    fun reportInsightsOverBudgetAndEmptyStatesAreHonest() {
        val overBudget = buildReportInsights(
            mode = ReportMode.Month,
            isCurrentPeriod = true,
            isCurrentMonth = true,
            budgetMinor = 10_000L,
            expenseMinor = 15_000L,
            comparison = null,
            daysLeftInMonth = 16,
            upcomingSubCount = 0,
            upcomingTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, overBudget.size)
        assertEquals("本月已超支 ¥50.00", overBudget[0].title)
        assertEquals("已花 ¥150.00 / 预算 ¥100.00", overBudget[0].body)
        assertTrue(overBudget.none { it.body.contains("每天可花") })

        val empty = buildReportInsights(
            mode = ReportMode.Month,
            isCurrentPeriod = true,
            isCurrentMonth = true,
            budgetMinor = 0L,
            expenseMinor = 5_000L,
            comparison = null,
            daysLeftInMonth = 16,
            upcomingSubCount = 0,
            upcomingTotalMinor = 0L,
            money = ::money
        )
        assertTrue(empty.isEmpty())
    }

    @Test
    fun comparisonInsightHandlesMoreAndEqual() {
        val more = buildReportInsights(
            mode = ReportMode.Month,
            isCurrentPeriod = true,
            isCurrentMonth = true,
            budgetMinor = 0L,
            expenseMinor = 10_000L,
            comparison = ExpenseComparison(
                currentMinor = 10_000L,
                previousMinor = 5_000L,
                periodLabel = "上月同期",
                basisLabel = "basis"
            ),
            daysLeftInMonth = 16,
            upcomingSubCount = 0,
            upcomingTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, more.size)
        assertEquals("比上月同期多花 ¥50.00", more[0].title)
        assertTrue(more[0].body.contains("· 多 100%"))

        val equal = buildReportInsights(
            mode = ReportMode.Month,
            isCurrentPeriod = true,
            isCurrentMonth = true,
            budgetMinor = 0L,
            expenseMinor = 5_000L,
            comparison = ExpenseComparison(
                currentMinor = 5_000L,
                previousMinor = 5_000L,
                periodLabel = "上月同期",
                basisLabel = "basis"
            ),
            daysLeftInMonth = 16,
            upcomingSubCount = 0,
            upcomingTotalMinor = 0L,
            money = ::money
        )
        assertEquals(1, equal.size)
        assertEquals("与上月同期持平", equal[0].title)
        assertEquals("对比期与本期均为 ¥50.00", equal[0].body)
    }
}
