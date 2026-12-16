package com.example.shouzhang.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * 根据用户选择的交易日期计算入库时间。
 *
 * - 新建且选今天：保留当前时刻，不改变现有“今天”的显示。
 * - 新建且补记过去：用所选日期 + 当前时刻，保证报表按该日期归属。
 * - 编辑：日期没变就保留原时间；改了日期则保留原来的时分秒。
 */
fun occurredAtForSelection(
    selectedDate: LocalDate,
    originalOccurredAt: Long? = null,
    nowMillis: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault()
): Long {
    val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
    if (originalOccurredAt != null) {
        val original = Instant.ofEpochMilli(originalOccurredAt).atZone(zone)
        if (original.toLocalDate() == selectedDate) return originalOccurredAt
        return selectedDate.atTime(original.toLocalTime())
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }
    if (selectedDate == now.toLocalDate()) return nowMillis
    return selectedDate.atTime(now.toLocalTime())
        .atZone(zone)
        .toInstant()
        .toEpochMilli()
}

fun localDateOf(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
