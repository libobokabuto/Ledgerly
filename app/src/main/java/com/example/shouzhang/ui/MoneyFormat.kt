package com.example.shouzhang.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

fun formatWhole(minor: Long): String =
    if (Privacy.hidden) "••••"
    else NumberFormat.getIntegerInstance(Locale.CHINA).format(abs(minor) / 100)

fun formatCents(minor: Long): String =
    if (Privacy.hidden) "••" else "%02d".format(abs(minor) % 100)

fun formatMoney(minor: Long): String =
    if (Privacy.hidden) "¥••••" else "¥${formatWhole(minor)}.${formatCents(minor)}"

fun formatSignedMoney(minor: Long, expense: Boolean): String =
    (if (expense) "-" else "+") + formatMoney(minor)

fun formatBalance(minor: Long): String =
    if (Privacy.hidden) "¥••••"
    else (if (minor < 0) "-" else "") + formatMoney(minor)

fun parseMoneyToMinor(input: String): Long? {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return null
    return try {
        BigDecimal(trimmed)
            .movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    } catch (_: NumberFormatException) {
        null
    }
}

fun transactionTimeLabel(epochMillis: Long): String {
    val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    val time = timeLabel(epochMillis)
    val today = LocalDate.now()
    return when (date) {
        today -> "今天 $time"
        today.minusDays(1) -> "昨天 $time"
        else -> "${date.monthValue}月${date.dayOfMonth}日 $time"
    }
}

fun timeLabel(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA))

fun weekdayLabel(date: LocalDate): String = when (date.dayOfWeek.value) {
    1 -> "周一"
    2 -> "周二"
    3 -> "周三"
    4 -> "周四"
    5 -> "周五"
    6 -> "周六"
    else -> "周日"
}

fun dueLabel(epochDay: Long, today: LocalDate = LocalDate.now()): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return when (date) {
        today -> "今天"
        today.plusDays(1) -> "明天"
        else -> "${date.monthValue}月${date.dayOfMonth}日 · ${weekdayLabel(date)}"
    }
}

fun budgetPercent(expenseMinor: Long, budgetMinor: Long): Int {
    if (budgetMinor <= 0) return 0
    return ((expenseMinor * 100.0) / budgetMinor).toInt().coerceIn(0, 999)
}
fun dateTimeLabel(epochMillis: Long): String {
    val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
    val localDate = date.toLocalDate()
    return "${localDate.monthValue}月${localDate.dayOfMonth}日 " +
        "${weekdayLabel(localDate)} " +
        date.format(DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA))
}