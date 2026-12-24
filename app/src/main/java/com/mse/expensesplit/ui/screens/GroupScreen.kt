package com.mse.expensesplit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.mse.expensesplit.data.BalanceFormatter
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.ExpenseErrors
import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.SettlementCalculator
import com.mse.expensesplit.ui.components.NumberInput
import com.mse.expensesplit.ui.components.PrimaryButton
import com.mse.expensesplit.ui.components.SecondaryButton
import com.mse.expensesplit.ui.components.SelectInput
import com.mse.expensesplit.ui.components.TextInput
import com.mse.expensesplit.ui.theme.Dimens
import java.util.Locale

/**
 * Field errors of the expense form. A null field means that field is valid.
 */
data class ExpenseFormErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
) {
    val isValid: Boolean
        get() = title == null && amount == null && payer == null && participants == null
}

/**
 * Week 3 validation rules: a title, a positive whole-toman amount that fits
 * in a Long, a payer from the group, and at least one participant from the group.
 */
fun validateExpenseForm(
    title: String,
    amountText: String,
    payerId: String?,
    participantIds: Set<String>,
    members: List<Member>
): ExpenseFormErrors {
    val errors = ExpenseValidator.validate(title, amountText, payerId, participantIds.toList(), members)
    return ExpenseFormErrors(
        title = errors.title,
        amount = errors.amount,
        payer = errors.payer,
        participants = errors.participants
    )
}

/**
 * One open group: its members, the Add Expense form, and the receipt with
 * the transfers that settle the group. Opened from a group row on Home.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(
    groupId: String
) {
    val group = GroupStore.groupById(groupId)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(group?.name ?: "Group") })
        }
    ) { padding ->
        if (group == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Group not found", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMd)
            ) {
                MembersSection(group)
                HorizontalDivider()
                ExpenseForm(group)
                HorizontalDivider()
                ReceiptSection(group)
            }
        }
    }
}

@Composable
private fun MembersSection(group: Group) {
    var name by rememberSaveable(group.id) { mutableStateOf("") }
    var nameError by rememberSaveable(group.id) { mutableStateOf<String?>(null) }

    Text("Members", style = MaterialTheme.typography.titleMedium)
    if (group.members.isEmpty()) {
        Text("No members yet. Add people before recording an expense.", style = MaterialTheme.typography.bodyMedium)
    } else {
        Text(
            group.members.joinToString("، ") { it.name },
            modifier = Modifier.testTag("memberList"),
            style = MaterialTheme.typography.bodyLarge
        )
    }
    TextInput(
        label = "Member name",
        value = name,
        onValueChange = { name = it; nameError = null },
        modifier = Modifier.testTag("memberName")
    )
    FieldError(nameError, "memberNameError")
    SecondaryButton(
        text = "Add member",
        onClick = {
            val trimmed = name.trim()
            nameError = when {
                trimmed.isEmpty() -> "Enter a name."
                group.members.any { it.name.equals(trimmed, ignoreCase = true) } -> "This name is already in the group."
                else -> null
            }
            if (nameError == null) {
                GroupStore.addMember(group.id, trimmed)
                name = ""
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("addMember")
    )
}

@Composable
private fun ExpenseForm(group: Group) {
    var title by rememberSaveable(group.id) { mutableStateOf("") }
    var amountText by rememberSaveable(group.id) { mutableStateOf("") }
    var payerId by rememberSaveable(group.id) { mutableStateOf<String?>(null) }
    var participantIds by remember(group.id) { mutableStateOf(setOf<String>()) }
    var errors by remember(group.id) { mutableStateOf(ExpenseErrors()) }

    Text("Add expense", style = MaterialTheme.typography.titleMedium)
    TextInput(
        label = "Title",
        value = title,
        onValueChange = { title = it; errors = errors.copy(title = null) },
        modifier = Modifier.testTag("expenseTitle")
    )
    FieldError(errors.title, "titleError")

    NumberInput(
        label = "Amount (tomans)",
        value = amountText,
        onValueChange = { amountText = it; errors = errors.copy(amount = null) },
        modifier = Modifier.testTag("expenseAmount")
    )
    FieldError(errors.amount, "amountError")

    SelectInput(
        label = "Paid by",
        options = group.members.map { it.name },
        selectedOption = group.members.firstOrNull { it.id == payerId }?.name,
        onOptionSelected = { selected ->
            payerId = group.members.firstOrNull { it.name == selected }?.id
            errors = errors.copy(payer = null)
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payer")
    )
    FieldError(errors.payer, "payerError")

    Text("Shared by", style = MaterialTheme.typography.bodyLarge)
    group.members.forEach { member ->
        val checked = member.id in participantIds
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    role = Role.Checkbox,
                    onValueChange = { isChecked ->
                        participantIds = if (isChecked) participantIds + member.id else participantIds - member.id
                        errors = errors.copy(participants = null)
                    }
                )
                .testTag("participant_${member.name}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = null)
            Text(member.name, style = MaterialTheme.typography.bodyLarge)
        }
    }
    FieldError(errors.participants, "participantsError")

    PrimaryButton(
        text = "Save expense",
        onClick = {
            val result = ExpenseValidator.validate(
                title = title,
                amountText = amountText,
                payerId = payerId,
                participantIds = participantIds.toList(),
                members = group.members
            )
            errors = result
            if (result.isValid) {
                GroupStore.addExpense(
                    group.id,
                    Expense(
                        title = title.trim(),
                        amount = amountText.toLong(),
                        paidById = payerId!!,
                        participantIds = group.members.map { it.id }.filter { it in participantIds }
                    )
                )
                title = ""
                amountText = ""
                payerId = null
                participantIds = emptySet()
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saveExpense")
    )
}

@Composable
private fun ReceiptSection(group: Group) {
    Text("Receipt", style = MaterialTheme.typography.titleMedium)
    if (group.expenses.isEmpty()) {
        Text(
            "No expenses yet.",
            modifier = Modifier.testTag("receiptEmpty"),
            style = MaterialTheme.typography.bodyMedium
        )
        return
    }

    val nameOf: (String) -> String = { id -> group.members.firstOrNull { it.id == id }?.name ?: "?" }

    group.expenses.forEach { expense ->
        Column(modifier = Modifier.testTag("receiptRow")) {
            Text(
                "${expense.title}: ${formatTomans(expense.amount)}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                "Paid by ${nameOf(expense.paidById)} · shared by ${expense.participantIds.joinToString("، ") { nameOf(it) }}",
                style = MaterialTheme.typography.bodyMedium
            )
            SecondaryButton(
                text = "Remove",
                onClick = { GroupStore.removeExpense(group.id, expense.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("removeExpense_${expense.id}")
            )
        }
    }

    Text(
        "Total: ${formatTomans(group.expenses.sumOf { it.amount })}",
        modifier = Modifier.testTag("receiptTotal"),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )

    Text("Balances", style = MaterialTheme.typography.titleSmall)
    val balances = SettlementCalculator.calculateBalances(group.members, group.expenses)
    balances.forEach { balance ->
        Text(
            BalanceFormatter.describe(balance),
            modifier = Modifier.testTag("balanceRow"),
            style = MaterialTheme.typography.bodyMedium
        )
    }

    Text("Who pays whom", style = MaterialTheme.typography.titleSmall)
    val transfers = SettlementCalculator.calculateTransfers(group.members, group.expenses)
    if (transfers.isEmpty()) {
        Text(
            "Everyone is settled. No payments needed.",
            modifier = Modifier.testTag("noTransfers"),
            style = MaterialTheme.typography.bodyMedium
        )
    } else {
        transfers.forEach { transfer ->
            Text(
                "${nameOf(transfer.fromId)} pays ${nameOf(transfer.toId)} ${formatTomans(transfer.amount)}",
                modifier = Modifier.testTag("transferRow"),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun FieldError(message: String?, tag: String) {
    if (message != null) {
        Text(
            message,
            modifier = Modifier.testTag(tag),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun formatTomans(amount: Long): String = String.format(Locale.US, "%,d tomans", amount)
