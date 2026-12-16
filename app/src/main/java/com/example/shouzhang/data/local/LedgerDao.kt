package com.example.shouzhang.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE isArchived = 0 ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts ORDER BY id")
    suspend fun getAll(): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Query("UPDATE accounts SET balanceMinor = balanceMinor + :delta WHERE id = :accountId")
    suspend fun adjustBalance(accountId: Long, delta: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AccountEntity>)

    @Insert
    suspend fun insert(item: AccountEntity): Long

    @Update
    suspend fun update(item: AccountEntity)

    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :accountId")
    suspend fun transactionCount(accountId: Long): Int

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CategoryEntity>)

    @Insert
    suspend fun insert(item: CategoryEntity): Long

    @Update
    suspend fun update(item: CategoryEntity)

    @Delete
    suspend fun delete(item: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(item: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<TransactionEntity>): List<Long>

    @Query("SELECT importHash FROM transactions WHERE importHash IS NOT NULL")
    suspend fun getAllImportHashes(): List<String>

    @Query("SELECT * FROM transactions ORDER BY id")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: Long): Int

    @Query(
        "SELECT COUNT(*) FROM transactions " +
            "WHERE note = :note AND amountMinor = :amountMinor " +
            "AND occurredAt >= :start AND occurredAt < :end"
    )
    suspend fun countMatching(note: String, amountMinor: Long, start: Long, end: Long): Int

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Query(
        "SELECT t.*, c.name AS categoryName, c.colorHex AS categoryColor, " +
            "a.name AS accountName " +
            "FROM transactions t " +
            "LEFT JOIN categories c ON c.id = t.categoryId " +
            "LEFT JOIN accounts a ON a.id = t.accountId " +
            "WHERE t.importHash IS NULL AND t.type = :type AND t.amountMinor = :amountMinor " +
            "AND t.accountId = :accountId AND t.occurredAt >= :start AND t.occurredAt <= :end " +
            "ORDER BY t.occurredAt DESC"
    )
    suspend fun getManualCandidates(
        type: String,
        amountMinor: Long,
        accountId: Long,
        start: Long,
        end: Long
    ): List<TransactionWithDetails>

    @Update
    suspend fun update(item: TransactionEntity)

    @Delete
    suspend fun delete(item: TransactionEntity)

    @Query(
        "SELECT * FROM transactions " +
            "WHERE occurredAt >= :start AND occurredAt < :end " +
            "ORDER BY occurredAt DESC"
    )
    fun observeBetween(start: Long, end: Long): Flow<List<TransactionEntity>>

    @Query(
        "SELECT t.*, c.name AS categoryName, c.colorHex AS categoryColor, " +
            "a.name AS accountName " +
            "FROM transactions t " +
            "LEFT JOIN categories c ON c.id = t.categoryId " +
            "LEFT JOIN accounts a ON a.id = t.accountId " +
            "ORDER BY t.occurredAt DESC " +
            "LIMIT :limit"
    )
    fun observeRecent(limit: Int): Flow<List<TransactionWithDetails>>

    @Query(
        "SELECT t.*, c.name AS categoryName, c.colorHex AS categoryColor, " +
            "a.name AS accountName " +
            "FROM transactions t " +
            "LEFT JOIN categories c ON c.id = t.categoryId " +
            "LEFT JOIN accounts a ON a.id = t.accountId " +
            "WHERE t.occurredAt >= :start AND t.occurredAt < :end " +
            "ORDER BY t.occurredAt DESC"
    )
    fun observeDetailsBetween(start: Long, end: Long): Flow<List<TransactionWithDetails>>

    @Query(
        "SELECT t.*, c.name AS categoryName, c.colorHex AS categoryColor, " +
            "a.name AS accountName " +
            "FROM transactions t " +
            "LEFT JOIN categories c ON c.id = t.categoryId " +
            "LEFT JOIN accounts a ON a.id = t.accountId " +
            "ORDER BY t.occurredAt DESC"
    )
    fun observeAllDetails(): Flow<List<TransactionWithDetails>>
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions WHERE isActive = 1 ORDER BY nextDueEpochDay ASC")
    fun observeActive(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions ORDER BY isActive DESC, nextDueEpochDay ASC")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SubscriptionEntity>)

    @Query("SELECT * FROM subscriptions WHERE isActive = 1")
    suspend fun getAllActive(): List<SubscriptionEntity>

    @Query("SELECT COUNT(*) FROM subscriptions WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: Long): Int

    @Query("SELECT * FROM subscriptions ORDER BY id")
    suspend fun getAll(): List<SubscriptionEntity>

    @Insert
    suspend fun insert(item: SubscriptionEntity): Long

    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()

    @Update
    suspend fun update(item: SubscriptionEntity)

    @Delete
    suspend fun delete(item: SubscriptionEntity)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE month = :month LIMIT 1")
    fun observeForMonth(month: String): Flow<BudgetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BudgetEntity>)

    @Query("SELECT * FROM budgets ORDER BY id")
    suspend fun getAll(): List<BudgetEntity>

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()
}
@Dao
interface TransferDao {
    @Insert
    suspend fun insert(item: TransferEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TransferEntity>)

    @Query("SELECT * FROM transfers ORDER BY occurredAt DESC")
    fun observeAll(): Flow<List<TransferEntity>>

    @Query(
        "SELECT * FROM transfers WHERE fromAccountId = :accountId OR toAccountId = :accountId " +
            "ORDER BY occurredAt DESC"
    )
    fun observeForAccount(accountId: Long): Flow<List<TransferEntity>>

    @Query("SELECT * FROM transfers ORDER BY id")
    suspend fun getAll(): List<TransferEntity>

    @Query("DELETE FROM transfers")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(item: TransferEntity)
}
