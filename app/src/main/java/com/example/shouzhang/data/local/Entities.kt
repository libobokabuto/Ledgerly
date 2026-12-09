package com.example.shouzhang.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val currency: String = "CNY",
    val balanceMinor: Long = 0,
    val colorHex: String = "#7FA0E6",
    val isArchived: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorHex: String,
    val type: String = "EXPENSE",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "transactions",
    indices = [
        Index("occurredAt"),
        Index("accountId"),
        Index("categoryId"),
        Index(value = ["importHash"], unique = true)
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountMinor: Long,
    val currency: String = "CNY",
    val fxRate: Double = 1.0,
    val amountBaseMinor: Long = amountMinor,
    val accountId: Long,
    val categoryId: Long,
    val note: String = "",
    val occurredAt: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val affectsBalance: Boolean = true,
    val importHash: String? = null,
    val importSource: String? = null,
    val merchant: String? = null
)

@Entity(
    tableName = "subscriptions",
    indices = [Index("nextDueEpochDay")]
)
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amountMinor: Long,
    val currency: String = "CNY",
    val fxRate: Double = 1.0,
    val accountId: Long,
    val categoryId: Long,
    val cycle: String = "MONTHLY",
    val anchorEpochDay: Long,
    val nextDueEpochDay: Long,
    val isActive: Boolean = true,
    val note: String = ""
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["month"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val month: String,
    val amountMinor: Long,
    val currency: String = "CNY"
)

data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,
    val categoryName: String?,
    val categoryColor: String?,
    val accountName: String?
)
@Entity(
    tableName = "transfers",
    indices = [Index("occurredAt"), Index("fromAccountId"), Index("toAccountId")]
)
data class TransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromAccountId: Long,
    val toAccountId: Long,
    val amountMinor: Long,
    val currency: String = "CNY",
    val note: String = "",
    val occurredAt: Long,
    val createdAt: Long = System.currentTimeMillis()
)