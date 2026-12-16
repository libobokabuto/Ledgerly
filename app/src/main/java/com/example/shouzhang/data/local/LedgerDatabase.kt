package com.example.shouzhang.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        SubscriptionEntity::class,
        BudgetEntity::class,
        TransferEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class LedgerDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun transferDao(): TransferDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE transactions ADD COLUMN affectsBalance INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL("UPDATE transactions SET affectsBalance = 0 WHERE id <= 7")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `transfers` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fromAccountId` INTEGER NOT NULL, " +
                        "`toAccountId` INTEGER NOT NULL, " +
                        "`amountMinor` INTEGER NOT NULL, " +
                        "`currency` TEXT NOT NULL, " +
                        "`note` TEXT NOT NULL, " +
                        "`occurredAt` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_occurredAt` ON `transfers` (`occurredAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_fromAccountId` ON `transfers` (`fromAccountId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_toAccountId` ON `transfers` (`toAccountId`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN merchant TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 0.10 及更早版本新增周期账单时，账户和分类被写死为 4 / 7。
                // 用户换过账户或分类后这两个 id 可能失效，升级时回退到可用默认值；
                // 仍然有效的选择不改动，避免破坏用户已有周期账单。
                db.execSQL(
                    "UPDATE subscriptions SET accountId = COALESCE(" +
                        "(SELECT id FROM accounts WHERE isArchived = 0 ORDER BY sortOrder, id LIMIT 1), " +
                        "(SELECT id FROM accounts ORDER BY sortOrder, id LIMIT 1), " +
                        "accountId) " +
                        "WHERE accountId NOT IN (SELECT id FROM accounts) " +
                        "OR accountId IN (SELECT id FROM accounts WHERE isArchived = 1)"
                )
                db.execSQL(
                    "UPDATE subscriptions SET categoryId = COALESCE(" +
                        "(SELECT id FROM categories WHERE type = 'EXPENSE' AND name = '其他' " +
                        "ORDER BY sortOrder, id LIMIT 1), " +
                        "(SELECT id FROM categories WHERE type = 'EXPENSE' ORDER BY sortOrder, id LIMIT 1), " +
                        "categoryId) " +
                        "WHERE categoryId NOT IN (SELECT id FROM categories WHERE type = 'EXPENSE')"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN importHash TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN importSource TEXT")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_importHash` " +
                        "ON `transactions` (`importHash`)"
                )
            }
        }

        @Volatile
        private var instance: LedgerDatabase? = null

        fun get(context: Context): LedgerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LedgerDatabase::class.java,
                    "ledger.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { instance = it }
            }
    }
}
