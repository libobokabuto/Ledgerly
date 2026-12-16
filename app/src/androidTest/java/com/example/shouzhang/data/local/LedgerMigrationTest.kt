package com.example.shouzhang.data.local

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LedgerMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        LedgerDatabase::class.java
    )

    private val databaseName = "migration-5-6-test.db"
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun cleanBefore() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun cleanAfter() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migration5To6RepairsSubscriptionReferencesAndKeepsUserData() {
        helper.createDatabase(databaseName, 5).apply {
            // 账户 2 已归档，应回退到仍可用的账户 1。
            execSQL(
                "INSERT INTO accounts (id,name,type,currency,balanceMinor,colorHex,isArchived,sortOrder) " +
                    "VALUES (1,'现金','SAVINGS','CNY',10000,'#8C8F98',0,1)"
            )
            execSQL(
                "INSERT INTO accounts (id,name,type,currency,balanceMinor,colorHex,isArchived,sortOrder) " +
                    "VALUES (2,'旧卡','SAVINGS','CNY',5000,'#5B8DEF',1,2)"
            )
            execSQL(
                "INSERT INTO categories (id,name,iconKey,colorHex,type,sortOrder) " +
                    "VALUES (1,'餐饮','restaurant','#E08060','EXPENSE',1)"
            )
            execSQL(
                "INSERT INTO categories (id,name,iconKey,colorHex,type,sortOrder) " +
                    "VALUES (2,'其他','other','#6F717A','EXPENSE',7)"
            )
            execSQL(
                "INSERT INTO categories (id,name,iconKey,colorHex,type,sortOrder) " +
                    "VALUES (3,'工资','income','#8CB4FF','INCOME',6)"
            )
            // 1: 归档账户 + 收入分类 -> 可用户 1 + 支出分类“其他”
            execSQL(
                "INSERT INTO subscriptions " +
                    "(id,name,amountMinor,currency,fxRate,accountId,categoryId,cycle," +
                    "anchorEpochDay,nextDueEpochDay,isActive,note) " +
                    "VALUES (1,'归档订阅',1000,'CNY',1.0,2,3,'MONTHLY',20000,20010,1,'a')"
            )
            // 2: 两个 id 都不存在 -> 回退到账户 1 和分类“其他”
            execSQL(
                "INSERT INTO subscriptions " +
                    "(id,name,amountMinor,currency,fxRate,accountId,categoryId,cycle," +
                    "anchorEpochDay,nextDueEpochDay,isActive,note) " +
                    "VALUES (2,'失效订阅',2000,'CNY',1.0,99,99,'MONTHLY',20000,20011,1,'b')"
            )
            // 3: 引用有效且是支出分类 -> 保持原样
            execSQL(
                "INSERT INTO subscriptions " +
                    "(id,name,amountMinor,currency,fxRate,accountId,categoryId,cycle," +
                    "anchorEpochDay,nextDueEpochDay,isActive,note) " +
                    "VALUES (3,'正常订阅',3000,'CNY',1.0,1,1,'MONTHLY',20000,20012,1,'c')"
            )
            // 4: 旧版本写死的 4/7 本次测试没有对应账户/分类 -> 回退
            execSQL(
                "INSERT INTO subscriptions " +
                    "(id,name,amountMinor,currency,fxRate,accountId,categoryId,cycle," +
                    "anchorEpochDay,nextDueEpochDay,isActive,note) " +
                    "VALUES (4,'旧默认订阅',4000,'CNY',1.0,4,7,'MONTHLY',20000,20013,1,'d')"
            )
            execSQL(
                "INSERT INTO transactions " +
                    "(id,type,amountMinor,currency,fxRate,amountBaseMinor,accountId,categoryId,note," +
                    "occurredAt,createdAt,affectsBalance,importHash,importSource,merchant) " +
                    "VALUES (1,'EXPENSE',500,'CNY',1.0,500,1,1,'旧流水',1700000000000," +
                    "1700000000000,1,NULL,NULL,'美团')"
            )
            execSQL(
                "INSERT INTO budgets (id,month,amountMinor,currency) " +
                    "VALUES (1,'2026-12',300000,'CNY')"
            )
            execSQL(
                "INSERT INTO transfers " +
                    "(id,fromAccountId,toAccountId,amountMinor,currency,note,occurredAt,createdAt) " +
                    "VALUES (1,1,2,1000,'CNY','转账',1700000000000,1700000000000)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            databaseName,
            6,
            true,
            LedgerDatabase.MIGRATION_5_6
        )
        try {
            val targets = mutableMapOf<Long, Pair<Long, Long>>()
            migrated.query(
                "SELECT id, accountId, categoryId FROM subscriptions ORDER BY id"
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    targets[cursor.getLong(0)] = cursor.getLong(1) to cursor.getLong(2)
                }
            }
            assertEquals(1L to 2L, targets[1L])
            assertEquals(1L to 2L, targets[2L])
            assertEquals(1L to 1L, targets[3L])
            assertEquals(1L to 2L, targets[4L])

            migrated.query(
                "SELECT type, amountMinor, accountId, categoryId, note, occurredAt, affectsBalance " +
                    "FROM transactions WHERE id = 1"
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals("EXPENSE", cursor.getString(0))
                assertEquals(500L, cursor.getLong(1))
                assertEquals(1L, cursor.getLong(2))
                assertEquals(1L, cursor.getLong(3))
                assertEquals("旧流水", cursor.getString(4))
                assertEquals(1_700_000_000_000L, cursor.getLong(5))
                assertEquals(1, cursor.getInt(6))
            }
            migrated.query("SELECT COUNT(*) FROM transfers").use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
            migrated.query("SELECT COUNT(*) FROM budgets").use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
            migrated.query("SELECT balanceMinor, isArchived FROM accounts WHERE id = 1")
                .use { cursor ->
                    cursor.moveToFirst()
                    assertEquals(10_000L, cursor.getLong(0))
                    assertEquals(0, cursor.getInt(1))
                }
            migrated.query("SELECT balanceMinor, isArchived FROM accounts WHERE id = 2")
                .use { cursor ->
                    cursor.moveToFirst()
                    assertEquals(5_000L, cursor.getLong(0))
                    assertEquals(1, cursor.getInt(1))
                }
        } finally {
            migrated.close()
        }
    }
}
