package com.example.shouzhang.data

import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.BudgetEntity
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.data.local.TransferEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupData(
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val transfers: List<TransferEntity> = emptyList()
)

object BackupCodec {
    private const val APP_ID = "shouzhang"
    private const val FORMAT_VERSION = 4

    fun encode(data: BackupData): String {
        val root = JSONObject()
        root.put("app", APP_ID)
        root.put("formatVersion", FORMAT_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("accounts", JSONArray().apply {
            data.accounts.forEach { put(accountJson(it)) }
        })
        root.put("categories", JSONArray().apply {
            data.categories.forEach { put(categoryJson(it)) }
        })
        root.put("transactions", JSONArray().apply {
            data.transactions.forEach { put(transactionJson(it)) }
        })
        root.put("subscriptions", JSONArray().apply {
            data.subscriptions.forEach { put(subscriptionJson(it)) }
        })
        root.put("budgets", JSONArray().apply {
            data.budgets.forEach { put(budgetJson(it)) }
        })
        root.put("transfers", JSONArray().apply {
            data.transfers.forEach { put(transferJson(it)) }
        })
        return root.toString(2)
    }

    fun decode(text: String, password: String? = null): BackupData {
        val plainText = if (BackupCrypto.isEncrypted(text)) {
            val supplied = password?.takeIf { it.isNotEmpty() }
                ?: throw BackupException("这份备份已加密，请输入密码")
            BackupCrypto.decrypt(text, supplied)
        } else {
            text
        }
        val root = runCatching { JSONObject(plainText) }
            .getOrElse { throw BackupException("备份文件格式不正确") }
        require(root.optString("app") == APP_ID) { "不是简账的备份文件" }
        val version = root.optInt("formatVersion", 1)
        require(version <= FORMAT_VERSION) { "备份文件版本过新，请先更新简账" }

        val accounts = root.optJSONArray("accounts").objects { it.toAccount() }
        val categories = root.optJSONArray("categories").objects { it.toCategory() }
        require(accounts.isNotEmpty()) { "备份里没有账户数据" }
        require(categories.isNotEmpty()) { "备份里没有分类数据" }

        return BackupData(
            accounts = accounts,
            categories = categories,
            transactions = root.optJSONArray("transactions").objects { it.toTransaction() },
            subscriptions = root.optJSONArray("subscriptions").objects { it.toSubscription() },
            budgets = root.optJSONArray("budgets").objects { it.toBudget() },
            transfers = root.optJSONArray("transfers").objects { it.toTransfer() }
        )
    }

    private fun accountJson(a: AccountEntity) = JSONObject().apply {
        put("id", a.id)
        put("name", a.name)
        put("type", a.type)
        put("currency", a.currency)
        put("balanceMinor", a.balanceMinor)
        put("colorHex", a.colorHex)
        put("isArchived", a.isArchived)
        put("sortOrder", a.sortOrder)
    }

    private fun categoryJson(c: CategoryEntity) = JSONObject().apply {
        put("id", c.id)
        put("name", c.name)
        put("iconKey", c.iconKey)
        put("colorHex", c.colorHex)
        put("type", c.type)
        put("sortOrder", c.sortOrder)
    }

    private fun transactionJson(t: TransactionEntity) = JSONObject().apply {
        put("id", t.id)
        put("type", t.type)
        put("amountMinor", t.amountMinor)
        put("currency", t.currency)
        put("fxRate", t.fxRate)
        put("amountBaseMinor", t.amountBaseMinor)
        put("accountId", t.accountId)
        put("categoryId", t.categoryId)
        put("note", t.note)
        put("occurredAt", t.occurredAt)
        put("createdAt", t.createdAt)
        put("affectsBalance", t.affectsBalance)
        t.importHash?.let { put("importHash", it) }
        t.importSource?.let { put("importSource", it) }
        t.merchant?.let { put("merchant", it) }
    }

    private fun subscriptionJson(s: SubscriptionEntity) = JSONObject().apply {
        put("id", s.id)
        put("name", s.name)
        put("amountMinor", s.amountMinor)
        put("currency", s.currency)
        put("fxRate", s.fxRate)
        put("accountId", s.accountId)
        put("categoryId", s.categoryId)
        put("cycle", s.cycle)
        put("anchorEpochDay", s.anchorEpochDay)
        put("nextDueEpochDay", s.nextDueEpochDay)
        put("isActive", s.isActive)
        put("note", s.note)
    }

    private fun budgetJson(b: BudgetEntity) = JSONObject().apply {
        put("id", b.id)
        put("month", b.month)
        put("amountMinor", b.amountMinor)
        put("currency", b.currency)
    }

    private fun transferJson(t: TransferEntity) = JSONObject().apply {
        put("id", t.id)
        put("fromAccountId", t.fromAccountId)
        put("toAccountId", t.toAccountId)
        put("amountMinor", t.amountMinor)
        put("currency", t.currency)
        put("note", t.note)
        put("occurredAt", t.occurredAt)
        put("createdAt", t.createdAt)
    }

    private fun JSONObject.toAccount() = AccountEntity(
        id = optLong("id"),
        name = optString("name"),
        type = optString("type", "SAVINGS"),
        currency = optString("currency", "CNY"),
        balanceMinor = optLong("balanceMinor"),
        colorHex = optString("colorHex", "#7FA0E6"),
        isArchived = optBoolean("isArchived", false),
        sortOrder = optInt("sortOrder", 0)
    )

    private fun JSONObject.toCategory() = CategoryEntity(
        id = optLong("id"),
        name = optString("name"),
        iconKey = optString("iconKey", "other"),
        colorHex = optString("colorHex", "#A5A7AE"),
        type = optString("type", "EXPENSE"),
        sortOrder = optInt("sortOrder", 0)
    )

    private fun JSONObject.toTransaction() = TransactionEntity(
        id = optLong("id"),
        type = optString("type", "EXPENSE"),
        amountMinor = optLong("amountMinor"),
        currency = optString("currency", "CNY"),
        fxRate = optDouble("fxRate", 1.0),
        amountBaseMinor = optLong("amountBaseMinor", optLong("amountMinor")),
        accountId = optLong("accountId"),
        categoryId = optLong("categoryId"),
        note = optString("note"),
        occurredAt = optLong("occurredAt"),
        createdAt = optLong("createdAt", optLong("occurredAt")),
        affectsBalance = optBoolean("affectsBalance", true),
        importHash = optString("importHash", "").ifBlank { null },
        importSource = optString("importSource", "").ifBlank { null },
        merchant = optString("merchant", "").ifBlank { null }
    )

    private fun JSONObject.toSubscription() = SubscriptionEntity(
        id = optLong("id"),
        name = optString("name"),
        amountMinor = optLong("amountMinor"),
        currency = optString("currency", "CNY"),
        fxRate = optDouble("fxRate", 1.0),
        accountId = optLong("accountId"),
        categoryId = optLong("categoryId"),
        cycle = optString("cycle", "MONTHLY"),
        anchorEpochDay = optLong("anchorEpochDay"),
        nextDueEpochDay = optLong("nextDueEpochDay"),
        isActive = optBoolean("isActive", true),
        note = optString("note")
    )

    private fun JSONObject.toBudget() = BudgetEntity(
        id = optLong("id"),
        month = optString("month"),
        amountMinor = optLong("amountMinor"),
        currency = optString("currency", "CNY")
    )

    private fun JSONObject.toTransfer() = TransferEntity(
        id = optLong("id"),
        fromAccountId = optLong("fromAccountId"),
        toAccountId = optLong("toAccountId"),
        amountMinor = optLong("amountMinor"),
        currency = optString("currency", "CNY"),
        note = optString("note"),
        occurredAt = optLong("occurredAt"),
        createdAt = optLong("createdAt", optLong("occurredAt"))
    )

    private fun <T> JSONArray?.objects(block: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return (0 until length()).map { block(getJSONObject(it)) }
    }
}
