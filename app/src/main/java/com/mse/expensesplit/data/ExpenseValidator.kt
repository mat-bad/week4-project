package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
)

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseErrors {
        val amount = amountText.toLongOrNull()
        return ExpenseErrors(
            amount = when {
                amountText.isBlank() -> "Enter an amount."
                amount == null -> "Enter a whole number of tomans."
                amount <= 0 -> "The amount must be more than zero."
                else -> null
            }
        )
    }
}
