package com.example.shouzhang.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerBalanceRulesTest {
    @Test
    fun expenseSubtractsAndIncomeAdds() {
        assertEquals(-2500L, LedgerMath.appliedBalanceDelta("EXPENSE", 2500))
        assertEquals(8000L, LedgerMath.appliedBalanceDelta("INCOME", 8000))
    }

    @Test
    fun deleteThenRestoreReturnsToOriginalBalance() {
        val start = 10_000L
        val applied = LedgerMath.appliedBalanceDelta("EXPENSE", 2500)
        val afterDelete = start - applied
        val afterUndo = afterDelete + LedgerMath.appliedBalanceDelta("EXPENSE", 2500)

        assertEquals(12_500L, afterDelete)
        assertEquals(start, afterUndo)
    }

    @Test
    fun unknownTypeDoesNotMoveBalance() {
        assertEquals(0L, LedgerMath.appliedBalanceDelta("TRANSFER", 2500))
    }
}
