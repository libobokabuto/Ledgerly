package com.example.shouzhang.data

import com.example.shouzhang.data.local.TransactionWithDetails
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

data class DuplicateCheckRow(
    val type: String,
    val amountMinor: Long,
    val occurredAt: Long,
    val note: String,
    val merchant: String
)

/**
 * 手工流水与导入账单的“疑似重复”检测（只提示，不删除、不跳过）。
 *
 * 粗筛：收支类型、金额、账户、本地日期相差不超过 1 天。
 * 细判：商户/备注至少有一组文本相似，避免只凭金额误报。
 */
object ManualDuplicateDetector {
    const val SIMILARITY_THRESHOLD = 0.5
    private const val CONTAINMENT_SIMILARITY = 0.85

    fun findCandidates(
        row: DuplicateCheckRow,
        importAccountId: Long,
        manualTransactions: List<TransactionWithDetails>,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<TransactionWithDetails> {
        if (row.amountMinor <= 0) return emptyList()
        val importedDate = Instant.ofEpochMilli(row.occurredAt).atZone(zone).toLocalDate()
        return manualTransactions.filter { candidate ->
            val tx = candidate.transaction
            tx.importHash == null &&
                tx.type == row.type &&
                tx.amountMinor == row.amountMinor &&
                tx.accountId == importAccountId &&
                localDate(tx.occurredAt, zone).let { date ->
                    abs(ChronoUnit.DAYS.between(date, importedDate)) <= 1
                } &&
                labelsSimilar(row.merchant, row.note, tx.merchant.orEmpty(), tx.note)
        }
    }

    fun labelsSimilar(
        importedMerchant: String,
        importedNote: String,
        manualMerchant: String,
        manualNote: String
    ): Boolean {
        val imported = listOf(importedMerchant, importedNote)
            .map(::normalize)
            .filter { it.isNotEmpty() }
        val manual = listOf(manualMerchant, manualNote)
            .map(::normalize)
            .filter { it.isNotEmpty() }
        if (imported.isEmpty() || manual.isEmpty()) return false
        return imported.any { left ->
            manual.any { right -> textSimilarity(left, right) >= SIMILARITY_THRESHOLD }
        }
    }

    fun textSimilarity(left: String, right: String): Double {
        val a = normalize(left)
        val b = normalize(right)
        if (a.isEmpty() || b.isEmpty()) return 0.0
        if (a == b) return 1.0
        val shorter = if (a.length <= b.length) a else b
        val longer = if (a.length <= b.length) b else a
        if (shorter.length >= 2 && longer.contains(shorter)) {
            return max(CONTAINMENT_SIMILARITY, dice(a, b))
        }
        return dice(a, b)
    }

    private fun normalize(raw: String): String =
        raw.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    private fun dice(a: String, b: String): Double {
        if (a.length < 2 || b.length < 2) return 0.0
        val left = bigrams(a)
        val right = bigrams(b)
        val total = left.size + right.size
        if (total == 0) return 0.0
        val rightCounts = right.groupingBy { it }.eachCount().toMutableMap()
        var matched = 0
        left.forEach { gram ->
            val count = rightCounts[gram] ?: 0
            if (count > 0) {
                matched++
                if (count == 1) rightCounts.remove(gram) else rightCounts[gram] = count - 1
            }
        }
        return 2.0 * matched / total
    }

    private fun bigrams(value: String): List<String> =
        (0 until value.length - 1).map { value.substring(it, it + 2) }

    private fun localDate(epochMillis: Long, zone: ZoneId) =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
}
