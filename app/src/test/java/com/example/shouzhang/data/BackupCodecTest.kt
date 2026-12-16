package com.example.shouzhang.data

import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.BudgetEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransferEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupCodecTest {
    private fun sampleData() = BackupData(
        accounts = listOf(
            AccountEntity(
                id = 1,
                name = "银行卡",
                type = "SAVINGS",
                currency = "CNY",
                balanceMinor = 123_456,
                colorHex = "#5B8DEF",
                isArchived = false,
                sortOrder = 4
            )
        ),
        categories = listOf(
            CategoryEntity(
                id = 2,
                name = "餐饮",
                iconKey = "restaurant",
                colorHex = "#E08060",
                type = "EXPENSE",
                sortOrder = 1
            )
        ),
        transactions = listOf(
            TransactionEntity(
                id = 11,
                type = "EXPENSE",
                amountMinor = 2_500,
                currency = "CNY",
                fxRate = 1.0,
                amountBaseMinor = 2_500,
                accountId = 1,
                categoryId = 2,
                note = "午饭",
                occurredAt = 1_700_000_000_000,
                createdAt = 1_700_000_100_000,
                affectsBalance = false,
                importHash = "hash-1",
                importSource = "ALIPAY",
                merchant = "美团"
            )
        ),
        subscriptions = listOf(
            SubscriptionEntity(
                id = 3,
                name = "房租",
                amountMinor = 300_000,
                currency = "CNY",
                fxRate = 1.0,
                accountId = 1,
                categoryId = 2,
                cycle = "MONTHLY",
                anchorEpochDay = 20_000,
                nextDueEpochDay = 20_030,
                isActive = true,
                note = "每月一号"
            )
        ),
        budgets = listOf(
            BudgetEntity(id = 4, month = "2026-12", amountMinor = 500_000, currency = "CNY")
        ),
        transfers = listOf(
            TransferEntity(
                id = 5,
                fromAccountId = 1,
                toAccountId = 7,
                amountMinor = 10_000,
                currency = "CNY",
                note = "搬到现金",
                occurredAt = 1_700_000_200_000,
                createdAt = 1_700_000_300_000
            )
        )
    )

    @Test
    fun plainJsonRoundTripPreservesAllSixSections() {
        val data = sampleData()
        val decoded = BackupCodec.decode(BackupCodec.encode(data))
        assertEquals(data, decoded)
    }

    @Test
    fun plainJsonStillDecodesWhenPasswordIsSuppliedOrNull() {
        val data = sampleData()
        val encoded = BackupCodec.encode(data)
        assertEquals(data, BackupCodec.decode(encoded, null))
        assertEquals(data, BackupCodec.decode(encoded, "unused-password"))
    }

    @Test
    fun legacyMinimalPlainJsonStillImports() {
        val legacy = """
            {
              "app": "shouzhang",
              "formatVersion": 1,
              "accounts": [
                {"id":1,"name":"现金","type":"SAVINGS","balanceMinor":0}
              ],
              "categories": [
                {"id":1,"name":"餐饮","iconKey":"restaurant","colorHex":"#E08060"}
              ]
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(legacy)
        assertEquals(1, decoded.accounts.size)
        assertEquals("现金", decoded.accounts.first().name)
        assertEquals(1, decoded.categories.size)
        assertEquals(emptyList<TransactionEntity>(), decoded.transactions)
        assertEquals(emptyList<SubscriptionEntity>(), decoded.subscriptions)
    }

    @Test
    fun encryptedBackupRequiresRightPassword() {
        val data = sampleData()
        val encrypted = BackupCrypto.encrypt(
            BackupCodec.encode(data),
            "backup-password",
            iterations = 10_000
        )
        assertEquals(data, BackupCodec.decode(encrypted, "backup-password"))

        val missing = assertThrows(BackupException::class.java) {
            BackupCodec.decode(encrypted)
        }
        assertEquals("这份备份已加密，请输入密码", missing.message)

        val wrong = assertThrows(BackupException::class.java) {
            BackupCodec.decode(encrypted, "wrong")
        }
        assertEquals("备份密码不正确", wrong.message)
    }

    @Test
    fun encodedBackupDoesNotContainSubscriptionHardcodedFallbackInNewData() {
        val data = sampleData().copy(
            subscriptions = listOf(
                SubscriptionEntity(
                    name = "会员",
                    amountMinor = 1_500,
                    accountId = 9,
                    categoryId = 8,
                    anchorEpochDay = 20_000,
                    nextDueEpochDay = 20_001
                )
            )
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(data))
        assertEquals(9L, decoded.subscriptions.single().accountId)
        assertEquals(8L, decoded.subscriptions.single().categoryId)
        assertFalse(decoded.subscriptions.single().accountId == 4L &&
            decoded.subscriptions.single().categoryId == 7L)
    }
}
