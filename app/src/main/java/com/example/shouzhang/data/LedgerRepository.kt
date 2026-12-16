package com.example.shouzhang.data

import androidx.room.withTransaction
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.BudgetEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransactionWithDetails
import com.example.shouzhang.data.local.TransferEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

class LedgerRepository(private val db: LedgerDatabase) {

    private val accountDao = db.accountDao()
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val subscriptionDao = db.subscriptionDao()
    private val budgetDao = db.budgetDao()
    private val transferDao = db.transferDao()

    val accounts = accountDao.observeAll()
    val categories = categoryDao.observeAll()
    val subscriptions = subscriptionDao.observeActive()
    val allSubscriptions = subscriptionDao.observeAll()
    val allTransfers = transferDao.observeAll()

    fun observeMonth(start: Long, end: Long) = transactionDao.observeBetween(start, end)
    fun observeDetailsBetween(start: Long, end: Long) =
        transactionDao.observeDetailsBetween(start, end)
    fun observeAllDetails() = transactionDao.observeAllDetails()
    fun observeRecent(limit: Int) = transactionDao.observeRecent(limit)
    fun observeBudget(month: String) = budgetDao.observeForMonth(month)

    suspend fun setBudget(month: String, amountMinor: Long) {
        budgetDao.insert(
            BudgetEntity(
                month = month,
                amountMinor = amountMinor
            )
        )
    }

    suspend fun existingImportHashes(): Set<String> =
        transactionDao.getAllImportHashes().toSet()

    suspend fun importTransactions(items: List<TransactionEntity>): Int {
        if (items.isEmpty()) return 0
        return db.withTransaction {
            transactionDao.insertAllIgnore(items).count { it != -1L }
        }
    }

    suspend fun addTransaction(
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String = "",
        occurredAt: Long = System.currentTimeMillis()
    ) {
        db.withTransaction {
            transactionDao.insert(
                TransactionEntity(
                    type = type,
                    amountMinor = amountMinor,
                    currency = "CNY",
                    fxRate = 1.0,
                    amountBaseMinor = amountMinor,
                    accountId = accountId,
                    categoryId = categoryId,
                    note = note.trim(),
                    occurredAt = occurredAt,
                    affectsBalance = true
                )
            )
            accountDao.adjustBalance(
                accountId,
                LedgerMath.appliedBalanceDelta(type, amountMinor)
            )
        }
    }

    suspend fun deleteTransaction(id: Long): TransactionEntity? {
        return db.withTransaction {
            val tx = transactionDao.getById(id) ?: return@withTransaction null
            if (tx.affectsBalance) {
                accountDao.adjustBalance(
                    tx.accountId,
                    -LedgerMath.appliedBalanceDelta(tx.type, tx.amountBaseMinor)
                )
            }
            transactionDao.delete(tx)
            tx
        }
    }

    suspend fun restoreDeletedTransaction(tx: TransactionEntity): Boolean {
        return db.withTransaction {
            if (transactionDao.getById(tx.id) != null) return@withTransaction false
            transactionDao.insert(tx)
            if (tx.affectsBalance) {
                accountDao.adjustBalance(
                    tx.accountId,
                    LedgerMath.appliedBalanceDelta(tx.type, tx.amountBaseMinor)
                )
            }
            true
        }
    }

    suspend fun updateTransaction(
        id: Long,
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String = "",
        occurredAt: Long
    ) {
        db.withTransaction {
            val old = transactionDao.getById(id) ?: return@withTransaction

            if (old.affectsBalance) {
                val revert = -LedgerMath.appliedBalanceDelta(old.type, old.amountBaseMinor)
                accountDao.adjustBalance(old.accountId, revert)
                val apply = LedgerMath.appliedBalanceDelta(type, amountMinor)
                accountDao.adjustBalance(accountId, apply)
            }

            transactionDao.update(
                old.copy(
                    type = type,
                    amountMinor = amountMinor,
                    amountBaseMinor = amountMinor,
                    categoryId = categoryId,
                    accountId = accountId,
                    note = note.trim(),
                    merchant = merchant.trim().ifBlank { null },
                    occurredAt = occurredAt
                )
            )
        }
    }

    suspend fun seedIfNeeded() {
        if (accountDao.count() > 0) return
        db.withTransaction {
            if (categoryDao.getAll().isEmpty()) {
                categoryDao.insertAll(
                    listOf(
                        CategoryEntity(1, "餐饮", "restaurant", "#E08060", "EXPENSE", 1),
                        CategoryEntity(2, "咖啡", "coffee", "#C9CBD2", "EXPENSE", 2),
                        CategoryEntity(3, "交通", "bus", "#7FA0E6", "EXPENSE", 3),
                        CategoryEntity(4, "购物", "shopping", "#E08060", "EXPENSE", 4),
                        CategoryEntity(5, "居住", "home", "#5B8DEF", "EXPENSE", 5),
                        CategoryEntity(6, "工资", "income", "#8CB4FF", "INCOME", 6),
                        CategoryEntity(7, "其他", "other", "#6F717A", "EXPENSE", 7)
                    )
                )
            }
            accountDao.insertAll(
                listOf(
                    AccountEntity(
                        name = "现金",
                        type = "SAVINGS",
                        colorHex = "#8C8F98",
                        sortOrder = 1
                    ),
                    AccountEntity(
                        name = "支付宝",
                        type = "ALIPAY",
                        colorHex = "#2E7CF6",
                        sortOrder = 2
                    ),
                    AccountEntity(
                        name = "微信",
                        type = "WECHAT",
                        colorHex = "#2FB56B",
                        sortOrder = 3
                    ),
                    AccountEntity(
                        name = "银行卡",
                        type = "SAVINGS",
                        colorHex = "#5B8DEF",
                        sortOrder = 4
                    )
                )
            )
        }
        ensureDefaultIncomeCategories()
    }
    suspend fun addSubscription(
        name: String,
        amountMinor: Long,
        cycle: String,
        nextDueEpochDay: Long,
        accountId: Long,
        categoryId: Long
    ) {
        subscriptionDao.insert(
            SubscriptionEntity(
                name = name.trim(),
                amountMinor = amountMinor,
                accountId = accountId,
                categoryId = categoryId,
                cycle = cycle,
                anchorEpochDay = nextDueEpochDay,
                nextDueEpochDay = nextDueEpochDay
            )
        )
    }

    suspend fun updateSubscription(item: SubscriptionEntity) {
        subscriptionDao.update(item)
    }

    suspend fun deleteSubscription(item: SubscriptionEntity) {
        subscriptionDao.delete(item)
    }

    /**
     * 周期账单到期自动入账。账户和分类使用订阅自身保存的值；如果历史数据里的
     * 引用已经失效（账户被归档、分类被改成收入），则回退到第一个可用默认值，
     * 并把修复后的引用写回订阅，避免下次继续出错。
     */
    suspend fun postDueSubscriptions(today: LocalDate): List<SubscriptionEntity> {
        val due = subscriptionDao.getAllActive().filter {
            LocalDate.ofEpochDay(it.nextDueEpochDay) == today
        }
        if (due.isEmpty()) return emptyList()

        val accounts = accountDao.getAll()
        val categories = categoryDao.getAll()
        val fallbackAccountId = accounts.firstOrNull { !it.isArchived }?.id
            ?: accounts.firstOrNull()?.id
        val fallbackCategoryId = categories.firstOrNull {
            it.type == "EXPENSE" && it.name == "其他"
        }?.id ?: categories.firstOrNull { it.type == "EXPENSE" }?.id
        val zone = ZoneId.systemDefault()
        val dayStart = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val occurredAt = today.atTime(LocalTime.now(zone))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
        val posted = mutableListOf<SubscriptionEntity>()

        db.withTransaction {
            due.forEach { subscription ->
                val accountId = subscription.accountId.takeIf { id ->
                    accounts.any { it.id == id && !it.isArchived }
                } ?: fallbackAccountId
                val categoryId = subscription.categoryId.takeIf { id ->
                    categories.any { it.id == id && it.type == "EXPENSE" }
                } ?: fallbackCategoryId
                if (accountId == null || categoryId == null) return@forEach

                val target = subscription.copy(
                    accountId = accountId,
                    categoryId = categoryId
                )
                val existing = transactionDao.countMatching(
                    target.name,
                    target.amountMinor,
                    dayStart,
                    dayEnd
                )
                if (existing == 0) {
                    transactionDao.insert(
                        TransactionEntity(
                            type = "EXPENSE",
                            amountMinor = target.amountMinor,
                            accountId = target.accountId,
                            categoryId = target.categoryId,
                            note = target.name,
                            occurredAt = occurredAt,
                            affectsBalance = true
                        )
                    )
                    accountDao.adjustBalance(
                        target.accountId,
                        LedgerMath.appliedBalanceDelta("EXPENSE", target.amountMinor)
                    )
                    posted += target
                }
                subscriptionDao.update(
                    target.copy(
                        nextDueEpochDay = nextDue(
                            LocalDate.ofEpochDay(target.nextDueEpochDay),
                            target.cycle
                        ).toEpochDay()
                    )
                )
            }
        }
        return posted
    }

    private fun nextDue(date: LocalDate, cycle: String): LocalDate = when (cycle) {
        "YEARLY" -> date.plusYears(1)
        "WEEKLY" -> date.plusWeeks(1)
        else -> date.plusMonths(1)
    }

    suspend fun manualDuplicateCandidates(
        row: DuplicateCheckRow,
        accountId: Long
    ): List<TransactionWithDetails> {
        val zone = ZoneId.systemDefault()
        val day = Instant.ofEpochMilli(row.occurredAt).atZone(zone).toLocalDate()
        val start = day.minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = day.plusDays(2).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        val rough = transactionDao.getManualCandidates(
            type = row.type,
            amountMinor = row.amountMinor,
            accountId = accountId,
            start = start,
            end = end
        )
        return ManualDuplicateDetector.findCandidates(row, accountId, rough, zone)
    }
    suspend fun resetToPersonalLedger() {
        db.withTransaction {
            transactionDao.deleteAll()
            transferDao.deleteAll()
            subscriptionDao.deleteAll()
            budgetDao.deleteAll()
            accountDao.deleteAll()
            accountDao.insertAll(
                listOf(
                    AccountEntity(
                        name = "现金",
                        type = "SAVINGS",
                        colorHex = "#8C8F98",
                        sortOrder = 1
                    ),
                    AccountEntity(
                        name = "支付宝",
                        type = "ALIPAY",
                        colorHex = "#2E7CF6",
                        sortOrder = 2
                    ),
                    AccountEntity(
                        name = "微信",
                        type = "WECHAT",
                        colorHex = "#2FB56B",
                        sortOrder = 3
                    ),
                    AccountEntity(
                        name = "银行卡",
                        type = "SAVINGS",
                        colorHex = "#5B8DEF",
                        sortOrder = 4
                    )
                )
            )
        }
    }

    suspend fun exportBackupJson(): String {
        val data = BackupData(
            accounts = accountDao.getAll(),
            categories = categoryDao.getAll(),
            transactions = transactionDao.getAll(),
            subscriptions = subscriptionDao.getAll(),
            budgets = budgetDao.getAll(),
            transfers = transferDao.getAll()
        )
        return BackupCodec.encode(data)
    }

    fun decodeBackup(text: String, password: String? = null): BackupData =
        BackupCodec.decode(text, password)

    suspend fun restoreBackup(text: String, password: String? = null): BackupData {
        val data = BackupCodec.decode(text, password)
        db.withTransaction {
            transactionDao.deleteAll()
            transferDao.deleteAll()
            subscriptionDao.deleteAll()
            budgetDao.deleteAll()
            accountDao.deleteAll()
            categoryDao.deleteAll()

            accountDao.insertAll(data.accounts)
            categoryDao.insertAll(data.categories)
            transactionDao.insertAll(data.transactions)
            subscriptionDao.insertAll(data.subscriptions)
            budgetDao.insertAll(data.budgets)
            transferDao.insertAll(data.transfers)
        }
        return data
    }

    suspend fun addTransfer(
        fromAccountId: Long,
        toAccountId: Long,
        amountMinor: Long,
        note: String
    ) {
        db.withTransaction {
            transferDao.insert(
                TransferEntity(
                    fromAccountId = fromAccountId,
                    toAccountId = toAccountId,
                    amountMinor = amountMinor,
                    note = note.trim(),
                    occurredAt = System.currentTimeMillis()
                )
            )
            accountDao.adjustBalance(fromAccountId, -amountMinor)
            accountDao.adjustBalance(toAccountId, amountMinor)
        }
    }

    suspend fun deleteTransfer(item: TransferEntity) {
        db.withTransaction {
            accountDao.adjustBalance(item.fromAccountId, item.amountMinor)
            accountDao.adjustBalance(item.toAccountId, -item.amountMinor)
            transferDao.delete(item)
        }
    }

    suspend fun addAccount(
        name: String,
        type: String,
        balanceMinor: Long,
        colorHex: String
    ) {
        accountDao.insert(
            AccountEntity(
                name = name.trim(),
                type = type,
                balanceMinor = balanceMinor,
                colorHex = colorHex
            )
        )
    }

    suspend fun updateAccount(item: AccountEntity) {
        accountDao.update(item)
    }

    suspend fun archiveAccount(item: AccountEntity) {
        accountDao.update(item.copy(isArchived = true))
    }

    suspend fun accountTransactionCount(id: Long): Int = accountDao.transactionCount(id)

    suspend fun ensureDefaultIncomeCategories() {
        val categories = categoryDao.getAll()
        val income = categories.filter { it.type == "INCOME" }
        val existingNames = income.map { it.name }.toSet()
        val defaults = listOf(
            Triple("奖金", "#8CB4FF", 8),
            Triple("退款", "#7FA0E6", 9),
            Triple("理财", "#D99A5B", 10),
            Triple("其他收入", "#A5A7AE", 11)
        ).filter { it.first !in existingNames }
        if (income.isNotEmpty() && income.size > 1) return
        if (income.isEmpty()) {
            categoryDao.insert(
                CategoryEntity(
                    name = "工资",
                    iconKey = "income",
                    colorHex = "#8CB4FF",
                    type = "INCOME",
                    sortOrder = 7
                )
            )
        }
        defaults.forEach { (name, color, order) ->
            categoryDao.insert(
                CategoryEntity(
                    name = name,
                    iconKey = "income",
                    colorHex = color,
                    type = "INCOME",
                    sortOrder = order
                )
            )
        }
    }

    suspend fun addCategory(name: String, type: String, colorHex: String) {
        categoryDao.insert(
            CategoryEntity(
                name = name.trim(),
                iconKey = if (type == "INCOME") "income" else "other",
                colorHex = colorHex,
                type = type
            )
        )
    }

    suspend fun updateCategory(item: CategoryEntity) {
        categoryDao.update(item)
    }

    suspend fun deleteCategory(item: CategoryEntity): Boolean {
        val used = transactionDao.countByCategory(item.id)
        val usedBySubscription = subscriptionDao.countByCategory(item.id)
        if (used > 0 || usedBySubscription > 0) return false
        categoryDao.delete(item)
        return true
    }
}
