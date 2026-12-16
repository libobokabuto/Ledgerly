package com.example.shouzhang.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyParsingTest {
    @Test
    fun parsesYuanToMinorUnits() {
        assertEquals(1234L, parseMoneyToMinor("12.34"))
        assertEquals(1000L, parseMoneyToMinor("10"))
        assertEquals(10L, parseMoneyToMinor("0.1"))
        assertEquals(0L, parseMoneyToMinor("0"))
    }

    @Test
    fun roundsHalfUpAtThirdDecimal() {
        assertEquals(1235L, parseMoneyToMinor("12.345"))
        assertEquals(123L, parseMoneyToMinor("1.234"))
    }

    @Test
    fun rejectsBlankAndNonNumericInput() {
        assertNull(parseMoneyToMinor(""))
        assertNull(parseMoneyToMinor("   "))
        assertNull(parseMoneyToMinor("abc"))
    }
}
