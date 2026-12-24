package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Week 4 UI check for the Week 3 incomplete-expense rule, run on the
 * harbor34 emulator (API 34).
 */
@RunWith(AndroidJUnit4::class)
class GroupScreenIncompleteExpenseTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun resetStore() {
        GroupStore.reset()
    }

    @Test
    fun incompleteExpense_showsFieldErrorsAndKeepsReceiptEmpty() {
        val group = GroupStore.createGroup("Trip")
        GroupStore.addMember(group.id, "Sara")
        GroupStore.addMember(group.id, "Ali")
        GroupStore.addMember(group.id, "Nima")

        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("expenseTitle").performTextInput("Taxi")
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        rule.onNodeWithTag("titleError").assertDoesNotExist()
        rule.onNodeWithTag("amountError").assertExists()
        rule.onNodeWithTag("payerError").assertExists()
        rule.onNodeWithTag("participantsError").assertExists()
        rule.onNodeWithTag("receiptEmpty").performScrollTo().assertIsDisplayed()
    }
}
