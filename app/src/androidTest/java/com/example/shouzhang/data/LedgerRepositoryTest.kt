package com.example.shouzhang.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.TransactionEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class LedgerRepositoryTest {
    private lateinit var db: LedgerDatabase
    private lateinit var repo: LedgerRepository
    private val zone = ZoneId.systemDefault()

    @Before
    fun setUp() {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LedgerRepository(db)
        runBlocking { repo.seedIfNeeded() }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun at(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    private suspend fun balance(id: Long): Long =
        db.accountDao().getAll().first { it.id == id }.balanceMinor

    @Test
    fun firstInstallSeedsFourEmptyAccountsAndNoSampleData() = runBlocking {
        val accounts = db.accountDao().getAll()
        assertEquals(4, accounts.size)
        assertEquals(listOf("现金", "支付宝", "微信", "银行卡"), accounts.map { it.name })
        assertTrue(accounts.all { it.balanceMinor == 0L })
        assertTrue(db.categoryDao().getAll().isNotEmpty())
        assertTrue(db.transactionDao().getAll().isEmpty())
        assertTrue(db.subscriptionDao().getAll().isEmpty())
        assertTrue(db.budgetDao().getAll().isEmpty())
        assertTrue(db.transferDao().getAll().isEmpty())
    }

    @Test
    fun manualExpenseUpdatesBalanceAndDeleteUndoRestoresIt() = runBlocking {
        val day = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        repo.addTransaction("EXPENSE", 2_500, 1, 1, "午饭", "美团", at(day, 13))

        val inserted = db.transactionDao().getAll().single()
        assertEquals(at(day, 13), inserted.occurredAt)
        assertTrue(inserted.affectsBalance)
        assertEquals(7_500L, balance(1))

        val deleted = repo.deleteTransaction(inserted.id)
        assertNotNull(deleted)
        assertEquals(10_000L, balance(1))
        assertTrue(db.transactionDao().getAll().isEmpty())

        assertTrue(repo.restoreDeletedTransaction(deleted!!))
        assertEquals(7_500L, balance(1))
        assertEquals(inserted, db.transactionDao().getById(inserted.id))
    }

    @Test
    fun incomeDeleteUndoUsesOppositeBalanceDirection() = runBlocking {
        val day = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        repo.addTransaction("INCOME", 5_000, 6, 1, "工资", "", at(day, 9))

        val tx = db.transactionDao().getAll().single()
        assertEquals(15_000L, balance(1))
        val deleted = repo.deleteTransaction(tx.id)!!
        assertEquals(10_000L, balance(1))
        assertTrue(repo.restoreDeletedTransaction(deleted))
        assertEquals(15_000L, balance(1))
    }

    @Test
    fun importedTransactionDoesNotTouchBalanceWhenDeletedOrRestored() = runBlocking {
        val day = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        val imported = TransactionEntity(
            type = "EXPENSE",
            amountMinor = 2_500,
            accountId = 1,
            categoryId = 1,
            note = "导入午饭",
            occurredAt = at(day, 13),
            affectsBalance = false,
            importHash = "import-hash-1",
            importSource = "ALIPAY"
        )
        assertEquals(1, repo.importTransactions(listOf(imported)))
        assertEquals(10_000L, balance(1))

        val stored = db.transactionDao().getAll().single()
        val deleted = repo.deleteTransaction(stored.id)!!
        assertEquals(10_000L, balance(1))
        assertTrue(repo.restoreDeletedTransaction(deleted))
        assertEquals(10_000L, balance(1))
        assertEquals(imported.copy(id = stored.id), db.transactionDao().getAll().single())
    }

    @Test
    fun editingDateAmountAndAccountMovesBalanceAndStoresActualDate() = runBlocking {
        val day = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        db.accountDao().adjustBalance(2, 10_000)
        repo.addTransaction("EXPENSE", 1_000, 1, 1, "原记录", "", at(day, 10))
        val tx = db.transactionDao().getAll().single()

        val backdated = day.minusDays(1)
        repo.updateTransaction(
            id = tx.id,
            type = "EXPENSE",
            amountMinor = 1_500,
            categoryId = 2,
            accountId = 2,
            note = "改过",
            merchant = "美团",
            occurredAt = at(backdated, 8)
        )

        val updated = db.transactionDao().getById(tx.id)!!
        assertEquals(at(backdated, 8), updated.occurredAt)
        assertEquals(1_500L, updated.amountMinor)
        assertEquals(2L, updated.accountId)
        assertEquals(2L, updated.categoryId)
        assertEquals(10_000L, balance(1))
        assertEquals(8_500L, balance(2))
    }

    @Test
    fun subscriptionAutoPostUsesSelectedAccountAndCategory() = runBlocking {
        val today = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        db.accountDao().adjustBalance(2, 10_000)
        repo.addSubscription(
            name = "会员",
            amountMinor = 1_500,
            cycle = "MONTHLY",
            nextDueEpochDay = today.toEpochDay(),
            accountId = 2,
            categoryId = 2
        )

        val posted = repo.postDueSubscriptions(today)
        assertEquals(1, posted.size)
        val tx = db.transactionDao().getAll().single()
        assertEquals("EXPENSE", tx.type)
        assertEquals(1_500L, tx.amountMinor)
        assertEquals(2L, tx.accountId)
        assertEquals(2L, tx.categoryId)
        assertEquals("会员", tx.note)
        assertTrue(tx.affectsBalance)
        assertEquals(today, localDateOf(tx.occurredAt, zone))
        assertEquals(8_500L, balance(2))
        assertEquals(10_000L, balance(1))

        val subscription = db.subscriptionDao().getAll().single()
        assertEquals(today.plusMonths(1).toEpochDay(), subscription.nextDueEpochDay)
        assertEquals(2L, subscription.accountId)
        assertEquals(2L, subscription.categoryId)
        assertTrue(repo.postDueSubscriptions(today).isEmpty())
        assertEquals(1, db.transactionDao().count())

        val deleted = repo.deleteTransaction(tx.id)!!
        assertEquals(10_000L, balance(2))
        assertTrue(repo.restoreDeletedTransaction(deleted))
        assertEquals(8_500L, balance(2))
    }

    @Test
    fun invalidSubscriptionReferencesFallBackAtRuntimeAndAreRepaired() = runBlocking {
        val today = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        repo.addSubscription(
            name = "失效订阅",
            amountMinor = 1_000,
            cycle = "MONTHLY",
            nextDueEpochDay = today.toEpochDay(),
            accountId = 999,
            categoryId = 999
        )

        val posted = repo.postDueSubscriptions(today)
        assertEquals(1, posted.size)
        val tx = db.transactionDao().getAll().single()
        assertEquals(1L, tx.accountId)
        assertEquals(7L, tx.categoryId)
        assertEquals(9_000L, balance(1))
        val subscription = db.subscriptionDao().getAll().single()
        assertEquals(1L, subscription.accountId)
        assertEquals(7L, subscription.categoryId)
    }

    @Test
    fun categoryUsedBySubscriptionCannotBeDeleted() = runBlocking {
        val today = LocalDate.of(2026, 12, 16)
        repo.addSubscription(
            "会员",
            1_000,
            "MONTHLY",
            today.toEpochDay(),
            accountId = 2,
            categoryId = 2
        )
        val category = db.categoryDao().getAll().first { it.id == 2L }
        assertFalse(repo.deleteCategory(category))
        assertTrue(db.categoryDao().getAll().any { it.id == 2L })
    }

    @Test
    fun manualDuplicateCandidatesMatchYesterdayAndIgnoreDifferentAccount() = runBlocking {
        val today = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 10_000)
        repo.addTransaction(
            type = "EXPENSE",
            amountMinor = 2_500,
            categoryId = 1,
            accountId = 1,
            note = "午饭",
            merchant = "美团",
            occurredAt = at(today.minusDays(1), 12)
        )
        val row = DuplicateCheckRow(
            type = "EXPENSE",
            amountMinor = 2_500,
            occurredAt = at(today, 13),
            note = "美团 · 午饭",
            merchant = "美团"
        )

        val candidates = repo.manualDuplicateCandidates(row, accountId = 1)
        assertEquals(1, candidates.size)
        assertEquals("午饭", candidates.single().transaction.note)
        assertTrue(repo.manualDuplicateCandidates(row, accountId = 2).isEmpty())
        assertTrue(
            repo.manualDuplicateCandidates(
                row.copy(occurredAt = at(today.plusDays(1), 13)),
                accountId = 1
            ).isEmpty()
        )
    }

    @Test
    fun plainAndEncryptedBackupsRestoreAllSectionsAndBalances() = runBlocking {
        val day = LocalDate.of(2026, 12, 16)
        db.accountDao().adjustBalance(1, 50_000)
        repo.addTransaction("EXPENSE", 2_500, 1, 1, "午饭", "美团", at(day, 13))
        repo.addTransaction("INCOME", 8_000, 6, 2, "工资", "", at(day, 9))
        repo.addSubscription(
            "房租",
            300_000,
            "MONTHLY",
            day.plusDays(5).toEpochDay(),
            accountId = 2,
            categoryId = 2
        )
        repo.setBudget("2026-12", 500_000)
        repo.addTransfer(1, 2, 1_000, "搬一点")

        val exported = repo.exportBackupJson()
        val original = repo.decodeBackup(exported)
        assertEquals(2, original.transactions.size)
        assertEquals(1, original.subscriptions.size)
        assertEquals(1, original.budgets.size)
        assertEquals(1, original.transfers.size)

        // 旧明文 JSON 恢复
        repo.resetToPersonalLedger()
        assertTrue(db.transactionDao().getAll().isEmpty())
        assertTrue(db.transferDao().getAll().isEmpty())
        val restored = repo.restoreBackup(exported)
        assertEquals(original, restored)
        assertEquals(original.accounts, db.accountDao().getAll())
        assertEquals(original.categories, db.categoryDao().getAll())
        assertEquals(original.transactions, db.transactionDao().getAll())
        assertEquals(original.subscriptions, db.subscriptionDao().getAll())
        assertEquals(original.budgets, db.budgetDao().getAll())
        assertEquals(original.transfers, db.transferDao().getAll())

        // 密码加密的自动备份恢复：错误密码必须拒绝且不改数据，正确密码完整恢复
        val encrypted = BackupCrypto.encrypt(exported, "auto-backup-password", 10_000)
        repo.resetToPersonalLedger()
        val wrong = runCatching { repo.restoreBackup(encrypted, "wrong-password") }
        assertTrue(wrong.isFailure)
        assertEquals("备份密码不正确", wrong.exceptionOrNull()?.message)
        assertTrue(db.transactionDao().getAll().isEmpty())

        val encryptedRestored = repo.restoreBackup(encrypted, "auto-backup-password")
        assertEquals(original, encryptedRestored)
        assertEquals(original.accounts, db.accountDao().getAll())
        assertEquals(original.categories, db.categoryDao().getAll())
        assertEquals(original.transactions, db.transactionDao().getAll())
        assertEquals(original.subscriptions, db.subscriptionDao().getAll())
        assertEquals(original.budgets, db.budgetDao().getAll())
        assertEquals(original.transfers, db.transferDao().getAll())
    }
}
