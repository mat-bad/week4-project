package com.mse.expensesplit

import com.mse.expensesplit.data.Balance
import com.mse.expensesplit.data.BalanceFormatter
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceFormatterTest {
    private val sara = Member(id = "sara", name = "Sara")

    @Test
    fun positiveNet_saysMemberIsOwed() {
        assertEquals("Sara is owed 40,000 tomans", BalanceFormatter.describe(Balance(sara, 40_000L)))
    }

    @Test
    fun negativeNet_saysMemberOwes() {
        assertEquals("Sara owes 50,000 tomans", BalanceFormatter.describe(Balance(sara, -50_000L)))
    }

    @Test
    fun zeroNet_saysMemberIsSettled() {
        assertEquals("Sara is settled", BalanceFormatter.describe(Balance(sara, 0L)))
    }
}
