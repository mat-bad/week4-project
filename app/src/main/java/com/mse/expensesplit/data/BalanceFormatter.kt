package com.mse.expensesplit.data

import java.util.Locale

object BalanceFormatter {
    fun describe(balance: Balance): String = when {
        balance.net > 0 -> "${balance.member.name} is owed ${formatTomans(balance.net)}"
        balance.net < 0 -> "${balance.member.name} owes ${formatTomans(-balance.net)}"
        else -> "${balance.member.name} is settled"
    }

    private fun formatTomans(amount: Long): String =
        String.format(Locale.US, "%,d tomans", amount)
}
