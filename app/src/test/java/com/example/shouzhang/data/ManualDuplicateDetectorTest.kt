package com.example.shouzhang.data

import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ManualDuplicateDetectorTest {
    private val zone = ZoneId.of("Asia/Shanghai")

    private fun at(text: String): Long =
        LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    private fun manual(
        id: Long = 1,
        type: String = "EXPENSE",
        amountMinor: Long = 2500,
        accountId: Long = 2,
        occurredAt: Long = at("2026-12-15T12:10:00"),
        note: String = "午饭",
        merchant: String? = "美团",
        importHash: String? = null
    ) = TransactionWithDetails(
        transaction = TransactionEntity(
            id = id,
            type = type,
            amountMinor = amountMinor,
            accountId = accountId,
            categoryId = 1,
            note = note,
            occurredAt = occurredAt,
            merchant = merchant,
            importHash = importHash,
            affectsBalance = true
        ),
        categoryName = "餐饮",
        categoryColor = "#E08060",
        accountName = "支付宝"
    )

    private fun imported(
        type: String = "EXPENSE",
        amountMinor: Long = 2500,
        occurredAt: Long = at("2026-12-16T12:30:00"),
        note: String = "美团 · 午饭",
        merchant: String = "美团"
    ) = DuplicateCheckRow(
        type = type,
        amountMinor = amountMinor,
        occurredAt = occurredAt,
        note = note,
        merchant = merchant
    )

    @Test
    fun flagsSameDayYesterdayManualWithSimilarMerchant() {
        val result = ManualDuplicateDetector.findCandidates(
            row = imported(),
            importAccountId = 2,
            manualTransactions = listOf(manual()),
            zone = zone
        )
        assertEquals(listOf(1L), result.map { it.transaction.id })
    }

    @Test
    fun flagsWhenLocalDateDiffersByOneDayAcrossMidnight() {
        val result = ManualDuplicateDetector.findCandidates(
            row = imported(occurredAt = at("2026-12-16T00:30:00")),
            importAccountId = 2,
            manualTransactions = listOf(
                manual(occurredAt = at("2026-12-15T23:30:00"), note = "午饭", merchant = "美团")
            ),
            zone = zone
        )
        assertEquals(1, result.size)
    }

    @Test
    fun doesNotFlagWhenDateDiffersByTwoDays() {
        val result = ManualDuplicateDetector.findCandidates(
            row = imported(),
            importAccountId = 2,
            manualTransactions = listOf(
                manual(occurredAt = at("2026-12-14T12:10:00"))
            ),
            zone = zone
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun doesNotFlagDifferentAmountAccountTypeOrUnrelatedText() {
        val candidates = listOf(
            manual(id = 1, amountMinor = 2501),
            manual(id = 2, accountId = 3),
            manual(id = 3, type = "INCOME"),
            manual(id = 4, note = "房租", merchant = "房东")
        )
        val result = ManualDuplicateDetector.findCandidates(
            row = imported(),
            importAccountId = 2,
            manualTransactions = candidates,
            zone = zone
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun ignoresImportedTransactionsAndOnlyChecksManualOnes() {
        val result = ManualDuplicateDetector.findCandidates(
            row = imported(),
            importAccountId = 2,
            manualTransactions = listOf(manual(importHash = "abc123")),
            zone = zone
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun containmentAndBigramSimilarityAreUsable() {
        assertTrue(
            ManualDuplicateDetector.labelsSimilar(
                importedMerchant = "瑞幸咖啡",
                importedNote = "瑞幸咖啡 · 生椰拿铁",
                manualMerchant = "瑞幸",
                manualNote = "拿铁"
            )
        )
        assertFalse(ManualDuplicateDetector.labelsSimilar("美团", "午饭", "房东", "房租"))
        assertTrue(ManualDuplicateDetector.textSimilarity("瑞幸咖啡", "瑞幸") > 0.8)
    }
}
