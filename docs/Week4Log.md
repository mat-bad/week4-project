# Week 4 Workshop Log — Student 40231068

Branch: `week4-40231068`

## Baseline

- AVD: `harbor34`, API 34 (Android 14), `sdk_gphone64_x86_64`
- `adb devices`:

  ```
  List of devices attached
  emulator-5554	device
  ```

- `./gradlew :app:testDebugUnitTest` before changes: `BUILD SUCCESSFUL`, 7 starter calculator tests passed.
- Test-protection rule added to `AGENTS.md`:

  > Do not modify, delete or @Ignore any file under `src/test` or `src/androidTest` unless I explicitly ask. Never weaken an assertion. After a code change, run `./gradlew :app:testDebugUnitTest` and report the real output.

## Red / Green commits

| Step | Commit | Result |
|---|---|---|
| Red: zero amount test | `d2f2864 test: reject a zero amount (red)` | `ExpenseValidatorTest > validate_zeroAmount_returnsAmountError FAILED` — `java.lang.AssertionError at ExpenseValidatorTest.kt:19`; 8 tests completed, 1 failed |
| Green: zero amount | `eaa25fe feat: reject a zero amount` | `BUILD SUCCESSFUL`; test folder unchanged |
| Red: no-participants test (agent-written) | `5d035d1 test: reject an expense with no participants (red)` | `ExpenseValidatorTest > validate_noParticipants_returnsError FAILED` — `java.lang.AssertionError at ExpenseValidatorTest.kt:29`; 9 tests completed, 1 failed |
| Green: no participants | `29a4cb2 feat: reject an expense with no participants` | `BUILD SUCCESSFUL`; test folder unchanged |

The agent-written test `validate_noParticipants_returnsError` checks behavior: title, amount and payer are valid, participants is empty, and `errors.participants` must be non-null. The production change only added the member-ID set and the participants rule.

## Break-check table

Each break was made by hand, the relevant test was run and had to turn red, then the break was undone and the tests were run green again.

| Deliberate break | Test that caught it | Observed result | After undo |
|---|---|---|---|
| `ExpenseValidator.kt`: `amount <= 0` → `amount < 0` | `validate_zeroAmount_returnsAmountError` | FAILED (AssertionError) | PASS |
| `ExpenseValidator.kt`: blank-title error set to `null` | `validate_blankTitle_returnsTitleError` | FAILED (AssertionError) | PASS |
| `BalanceFormatter.kt`: `balance.net > 0` → `balance.net >= 0` | `zeroNet_saysMemberIsSettled` | FAILED (AssertionError) | PASS |
| `GroupScreen.kt`: Remove button `onClick` → no-op | `removeExpense_removesFromReceiptAndShowsEmptyState` | FAILED (assertion: component not displayed) | PASS |

## Flaky test

- Alone: `./gradlew :app:testDebugUnitTest -PincludeFlaky --tests "com.mse.expensesplit.GroupStoreOrderTest.storeStartsEmpty"` → `BUILD SUCCESSFUL` (green).
- In the suite: `./gradlew :app:testDebugUnitTest -PincludeFlaky` → `GroupStoreOrderTest > storeStartsEmpty FAILED`; 11 tests completed, 1 failed.
- Cause (one sentence): `GroupStore` is a shared singleton, so the group created by `createGroup_canBeFoundById` was still present when `storeStartsEmpty` ran in the same JVM.
- Fix: `8f34182 fix: reset shared GroupStore state before each order test` adds `GroupStore.reset()` and calls it in `@Before` in `GroupStoreOrderTest` without changing any assertion. Both the alone run and the full `-PincludeFlaky` suite then passed.

## Scenario card

Scenario: Taxi, then dinner
Start: group "Trip" with Sara, Ali, Nima; no expenses

Actions:
1. Taxi 90,000, payer Sara, shared by all three
2. Dinner 60,000, payer Ali, shared by all three

Expected:
- after 1: total 90,000; Ali → Sara 30,000; Nima → Sara 30,000
- after 2: total 150,000; Nima → Sara 40,000; Nima → Ali 10,000
- Net: Sara +40,000, Ali +10,000, Nima −50,000 (SettlementCalculator's rule)

## Planted-bug agent run (mobile-mcp)

Tester role: only mobile-mcp device actions were used; no files were edited and no builds were run. Device: `harbor34` (AVD, API 34). Installed `planted-bug.apk` on `com.mse.expensesplit` after uninstalling the previous package.

| Step | Action | Observed (element list / screen) | Evidence | Result |
|---|---|---|---|---|
| Setup | Create group "Trip"; add Sara, Ali, Nima | Members: `Sara، Ali، Nima`; receipt: `No expenses yet.` | `01_group_created.png`, `02_members_added.png` | PASS |
| 1 | Add Taxi 90,000, payer Sara, participants Sara/Ali/Nima | `Taxi: 90,000 tomans`; `Paid by Sara · shared by Sara، Ali، Nima`; `Total: 90,000 tomans`; `Ali pays Sara 30,000 tomans`; `Nima pays Sara 30,000 tomans` | `03_taxi_receipt.png`, `04_taxi_transfers.png` | PASS |
| 2 | Add Dinner 60,000, payer Ali, participants Sara/Ali/Nima | Both expenses listed; `Total: 150,000 tomans`; but transfers shown are `Sara pays Ali 20,000 tomans` and `Nima pays Ali 20,000 tomans` | `05_two_expenses_total.png`, `06_planted_bug_transfers.png` | FAIL |

Expected after step 2: Nima → Sara 40,000 and Nima → Ali 10,000 (net Sara +40,000, Ali +10,000, Nima −50,000). Observed transfers are exactly the settlement of Dinner alone (Sara −20,000, Ali +40,000, Nima −20,000), even though the expense list and total include both expenses. This indicates the planted build is dropping/ignoring the earlier expense when computing balances/transfers. Step 1 passed, so the bug is specifically in how multiple expenses are accumulated or passed to settlement.

## Homework features (test-first)

| Feature | Test commit (red) | Feature commit (green) |
|---|---|---|
| Complete `ExpenseValidator` rules (title, payer, malformed/negative amount) and wire the form to `ExpenseValidator` | `2defec0 test: cover title, payer and malformed amount rules (red)` — 2 failed (blank title, payer not in group) | `58ebaf2 feat: complete ExpenseValidator rules and wire the form to it` |
| Show each member's net balance on the receipt via `BalanceFormatter` | `6e6c69c test: describe member balances on the receipt (red)` — 3 BalanceFormatter tests failed | `34f0279 feat: show each member's balance on the receipt` |
| Remove an expense from the receipt | `7ba3fe7 test: remove an expense from the receipt (red)` — instrumented test failed: no `removeExpense_taxi` node | `181ed63 feat: let users remove an expense from the receipt` |

Additional UI test for Week 3's incomplete-expense check, run on named device `harbor34` (API 34): `d030460 test: cover the incomplete-expense check on device`. It fills only the title, taps Save expense, verifies amount/payer/participants errors exist, title error does not, and the receipt stays empty.

## Executed commands (real commands copied exactly)

```sh
./gradlew :app:testDebugUnitTest --offline --console=plain
./gradlew :app:testDebugUnitTest -PincludeFlaky --tests "com.mse.expensesplit.GroupStoreOrderTest.storeStartsEmpty" --offline --console=plain
./gradlew :app:testDebugUnitTest -PincludeFlaky --offline --console=plain
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.mse.expensesplit.GroupScreenRemoveExpenseTest --console=plain
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.mse.expensesplit.GroupScreenIncompleteExpenseTest --console=plain
./gradlew :app:assembleDebug --offline --console=plain
./gradlew :app:connectedDebugAndroidTest --console=plain
```
