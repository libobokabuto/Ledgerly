package com.example.shouzhang.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TransactionDatesTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun newTransactionTodayKeepsCurrentMoment() {
        val now = Instant.parse("2026-12-16T10:30:00Z").toEpochMilli()
        val result = occurredAtForSelection(
            selectedDate = LocalDate.of(2026, 12, 16),
            originalOccurredAt = null,
            nowMillis = now,
            zone = utc
        )
        assertEquals(now, result)
    }

    @Test
    fun backdatedTransactionUsesSelectedDateAndCurrentTime() {
        val now = Instant.parse("2026-12-16T10:30:00Z").toEpochMilli()
        val result = occurredAtForSelection(
            selectedDate = LocalDate.of(2026, 12, 14),
            originalOccurredAt = null,
            nowMillis = now,
            zone = utc
        )
        assertEquals(
            Instant.parse("2026-12-14T10:30:00Z").toEpochMilli(),
            result
        )
    }

    @Test
    fun editingWithoutChangingDatePreservesOriginalMillis() {
        val original = Instant.parse("2026-12-16T08:15:42.123Z").toEpochMilli()
        val result = occurredAtForSelection(
            selectedDate = LocalDate.of(2026, 12, 16),
            originalOccurredAt = original,
            nowMillis = Instant.parse("2026-12-20T01:00:00Z").toEpochMilli(),
            zone = utc
        )
        assertEquals(original, result)
    }

    @Test
    fun editingToAnotherDayKeepsOriginalClockTime() {
        val original = Instant.parse("2026-12-16T08:15:42Z").toEpochMilli()
        val result = occurredAtForSelection(
            selectedDate = LocalDate.of(2026, 12, 14),
            originalOccurredAt = original,
            nowMillis = Instant.parse("2026-12-20T01:00:00Z").toEpochMilli(),
            zone = utc
        )
        assertEquals(
            Instant.parse("2026-12-14T08:15:42Z").toEpochMilli(),
            result
        )
    }

    @Test
    fun usesSelectedLocalDateAcrossTimeZoneBoundary() {
        val shanghai = ZoneId.of("Asia/Shanghai")
        val now = Instant.parse("2026-12-16T17:30:00Z").toEpochMilli() // 12-17 01:30 上海
        val result = occurredAtForSelection(
            selectedDate = LocalDate.of(2026, 12, 16),
            originalOccurredAt = null,
            nowMillis = now,
            zone = shanghai
        )
        assertEquals(
            LocalDate.of(2026, 12, 16),
            localDateOf(result, shanghai)
        )
    }
}
