package com.example.shouzhang.data

import androidx.room.withTransaction
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.BudgetEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransferEntity
import java.time.LocalDate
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
        merchant: String = ""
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
                    occurredAt = System.currentTimeMillis()
                )
            )
            val delta = if (type == "INCOME") amountMinor else -amountMinor
            accountDao.adjustBalance(accountId, delta)
        }
    }

    suspend fun deleteTransaction(id: Long) {
        db.withTransaction {
            val tx = transactionDao.getById(id) ?: return@withTransaction
            if (tx.affectsBalance) {
                val delta = if (tx.type == "EXPENSE") tx.amountBaseMinor else -tx.amountBaseMinor
                accountDao.adjustBalance(tx.accountId, delta)
            }
            transactionDao.delete(tx)
        }
    }

    suspend fun updateTransaction(
        id: Long,
        type: String,
        amountMinor: Long,
        categoryId: Long,
        accountId: Long,
        note: String,
        merchant: String = ""
    ) {
        db.withTransaction {
            val old = transactionDao.getById(id) ?: return@withTransaction

            if (old.affectsBalance) {
                val revert = if (old.type == "INCOME") -old.amountBaseMinor else old.amountBaseMinor
                accountDao.adjustBalance(old.accountId, revert)
                val apply = if (type == "INCOME") amountMinor else -amountMinor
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
                    merchant = merchant.trim().ifBlank { null }
                )
            )
        }
    }

    suspend fun seedIfNeeded() {
        if (accountDao.count() > 0) return
        db.withTransaction {
            val today = LocalDate.now()
            val zone = ZoneId.systemDefault()
            val monthStart = today.withDayOfMonth(1)

            fun at(date: LocalDate, hour: Int, minute: Int): Long =
                date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

            accountDao.insertAll(
                listOf(
                    AccountEntity(1, "招商银行", "SAVINGS", "CNY", 1_248_020, "#C24B3F", false, 1),
                    AccountEntity(2, "支付宝", "ALIPAY", "CNY", 124_050, "#2F6FB8", false, 2),
                    AccountEntity(3, "微信", "WECHAT", "CNY", 86_000, "#1D9A6C", false, 3),
                    AccountEntity(4, "Plasma 卡", "VIRTUAL", "CNY", 49_130, "#566A8C", false, 4),
                    AccountEntity(5, "工行信用卡", "CREDIT", "CNY", -320_000, "#3C4240", false, 5),
                    AccountEntity(6, "花呗", "CREDIT", "CNY", -164_000, "#2F6FB8", false, 6)
                )
            )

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

            transactionDao.insertAll(
                listOf(
                    TransactionEntity(
                        type = "INCOME",
                        amountMinor = 1_860_000,
                        accountId = 1,
                        categoryId = 6,
                        note = "工资",
                        occurredAt = at(monthStart, 9, 0)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 420_000,
                        accountId = 1,
                        categoryId = 5,
                        note = "房租",
                        occurredAt = at(monthStart, 10, 0)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 47_390,
                        accountId = 3,
                        categoryId = 4,
                        note = "山姆会员店",
                        occurredAt = at(monthStart.plusDays(2), 18, 30)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 24_580,
                        accountId = 2,
                        categoryId = 1,
                        note = "海底捞",
                        occurredAt = at(monthStart.plusDays(4), 19, 20)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 2_720,
                        accountId = 2,
                        categoryId = 1,
                        note = "麦当劳",
                        occurredAt = at(today, 12, 31)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 1_290,
                        accountId = 3,
                        categoryId = 2,
                        note = "瑞幸咖啡",
                        occurredAt = at(today, 14, 39)
                    ),
                    TransactionEntity(
                        type = "EXPENSE",
                        amountMinor = 1_000,
                        accountId = 3,
                        categoryId = 1,
                        note = "便利店早餐",
                        occurredAt = at(today, 7, 45)
                    )
                ).map { it.copy(affectsBalance = false) }
            )

            subscriptionDao.insertAll(
                listOf(
                    SubscriptionEntity(
                        id = 1,
                        name = "Claude Max",
                        amountMinor = 83_431,
                        accountId = 4,
                        categoryId = 7,
                        cycle = "MONTHLY",
                        anchorEpochDay = today.plusDays(1).toEpochDay(),
                        nextDueEpochDay = today.plusDays(1).toEpochDay()
                    ),
                    SubscriptionEntity(
                        id = 2,
                        name = "Telegram Premium",
                        amountMinor = 3_331,
                        accountId = 4,
                        categoryId = 7,
                        cycle = "MONTHLY",
                        anchorEpochDay = today.plusDays(3).toEpochDay(),
                        nextDueEpochDay = today.plusDays(3).toEpochDay()
                    )
                )
            )

            budgetDao.insert(
                BudgetEntity(
                    month = YearMonth.from(today).toString(),
                    amountMinor = 1_200_000
                )
            )
        }
    }

    suspend fun addSubscription(
        name: String,
        amountMinor: Long,
        cycle: String,
        nextDueEpochDay: Long
    ) {
        subscriptionDao.insert(
            SubscriptionEntity(
                name = name.trim(),
                amountMinor = amountMinor,
                accountId = 4,
                categoryId = 7,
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

    fun decodeBackup(text: String): BackupData = BackupCodec.decode(text)

    suspend fun restoreBackup(text: String): BackupData {
        val data = BackupCodec.decode(text)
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
        if (used > 0) return false
        categoryDao.delete(item)
        return true
    }
}