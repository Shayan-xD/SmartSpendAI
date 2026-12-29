# SmartSpend — New Analysis Actions (for the prompt rewrite)

Five new dispatcher actions backed by `FinancialAnalysisService`. All are read-only.

**Shared conventions**
- "Today" and "current month" are in the **Asia/Karachi** time zone, the same as `CURRENT_DATE` in the extraction prompt.
- Amounts are rounded to 2 decimals (HALF_UP). Percentages are 0–100+ scale with 2 decimals (e.g. `82.50` = 82.5%).
- Dates are ISO strings (`YYYY-MM-DD`).
- Missing or invalid required input returns `NEEDS_INPUT` with a message naming the field. Examples: month outside 1–12, start date after end date, limit/months below 1, unknown category.
- Budgets are per category per month. "Budgeted categories" means categories that have a budget for the month in question.

---

## 1. `PROJECT_MONTH_END`

**Data:** `{"month": number, "year": number}`
- **Required:** `month` (1–12), `year` (4 digits). If the user doesn't name a month, use the month and year of CURRENT_DATE.
- **Optional:** none.

**When to use:** "will I go over budget this month?", "how much will I spend by month end?", "at this rate what will I spend in October?"

**Returns:** `MonthEndProjectionResponse`

| Field | Meaning |
|---|---|
| `month`, `year` | the month projected |
| `hasData` | **false = a future month.** Nothing has been spent, so nothing is projected. Every spending, projection and day field except `daysInMonth` is null. Reply that the month hasn't started yet. **Never estimate.** (`hasBudget`/`totalBudget` are still filled in if a budget already exists for that month.) |
| `monthComplete` | **true = a past month.** The "projected" figures are the actual final totals. Describe them as actual, not projected. |
| `daysInMonth` | number of days in the month |
| `daysElapsed` | days counted so far, including today. Equals `daysInMonth` for a past month. |
| `daysLeft` | days remaining after today. 0 for a past month. |
| `totalSpentSoFar` | all spending in all categories from the 1st through today (the whole month if past) |
| `averagePerDay` | `totalSpentSoFar ÷ daysElapsed` |
| `projectedMonthEndTotal` | expected total spending in all categories by month end at the current daily rate |
| `hasBudget` | **false = no budgets set for this month.** `totalBudget`, `budgetedSpentSoFar`, `projectedBudgetedTotal` and `projectedDifference` are null. Say no budget is set and still report the overall projection. |
| `totalBudget` | sum of the month's category budgets |
| `budgetedSpentSoFar` | spending so far in budgeted categories only |
| `projectedBudgetedTotal` | expected month-end spending in budgeted categories only |
| `projectedDifference` | `totalBudget − projectedBudgetedTotal`. **Positive = projected under budget by that amount. Negative = projected over budget by that amount.** |
| `projectedOverBudget` | true when `projectedDifference` < 0 |
| `unbudgetedSpentSoFar` | spending in categories with no budget. **Not part of the budget comparison.** Mention it separately if relevant. |

**Do not recompute:** `averagePerDay`, `projectedMonthEndTotal`, `projectedBudgetedTotal`, `projectedDifference`, `unbudgetedSpentSoFar`. The budget comparison covers budgeted categories only. Never compare `projectedMonthEndTotal` (all categories) to `totalBudget`.

---

## 2. `GET_SAFE_TO_SPEND`

**Data:** `{}`
- **Required / optional:** none. Always uses the current month.

**When to use:** "how much can I spend per day?", "what's safe to spend?", "how much do I have left to spend today?"

**Returns:** `SafeToSpendResponse`

| Field | Meaning |
|---|---|
| `month`, `year` | the current month |
| `hasBudget` | **false = no budgets set for this month.** `totalBudget`, `budgetedSpent`, `remainingBudget` and `safeToSpendPerDay` are null. Say that a safe-to-spend figure needs a budget. **Never invent one.** |
| `totalBudget` | sum of this month's category budgets |
| `budgetedSpent` | this month's spending in budgeted categories only. Unbudgeted spending is ignored. |
| `remainingBudget` | `totalBudget − budgetedSpent`. **Can be negative**, which means already over budget by that amount. |
| `overBudget` | **true = budget already exceeded.** `safeToSpendPerDay` is 0. Say the budget is exceeded and by how much (the absolute value of `remainingBudget`). |
| `daysLeftIncludingToday` | days left in the month counting today. Always ≥ 1. |
| `lastDayOfMonth` | **true = today is the last day.** `safeToSpendPerDay` equals all of `remainingBudget`. Phrase it as "you can spend X today". |
| `safeToSpendPerDay` | `remainingBudget ÷ daysLeftIncludingToday`, or 0 when over budget |

**Do not recompute:** `remainingBudget`, `safeToSpendPerDay`. This is **budget-based** (budgeted categories only), not income minus expenses.

---

## 3. `GET_SPENDING_ALERTS`

**Data:** `{}`
- **Required / optional:** none. Always uses the current month.

**When to use:** "any warnings?", "am I overspending anywhere?", "which budgets are in trouble?", "anything I should worry about this month?"

**Returns:** a **list** of `SpendingAlertResponse`, sorted most severe first, then by `percentageUsed` highest first.
- **Empty list = nothing to report.** Either there are no budgets this month or every budget is comfortably within limits. Say so plainly and don't invent alerts. (The list alone can't tell you which of the two it is.)
- **Each budgeted category appears at most once**, with only its most severe alert.

| Field | Meaning |
|---|---|
| `type` | alert type, see below |
| `severity` | `CRITICAL` or `WARNING`, see below |
| `category` | category name |
| `budgetLimit` | the category's budget for this month |
| `spentAmount` | spending in this category this month |
| `percentageUsed` | `spentAmount` as a percentage of `budgetLimit` |
| `projectedAmount` | **only set for `PROJECTED_OVERSPEND`**: expected month-end spending in this category at the current daily rate. Null for other types. |

**Alert types:**

| `type` | `severity` | Meaning |
|---|---|---|
| `BUDGET_EXCEEDED` | `CRITICAL` | spent **more than** the limit. Overspent amount = `spentAmount − budgetLimit`. |
| `PROJECTED_OVERSPEND` | `WARNING` | still within the limit now, but at the current pace will exceed it by month end (`projectedAmount` > `budgetLimit`). Only raised once **at least 7 days** of the month have passed. |
| `BUDGET_NEAR_LIMIT` | `WARNING` | **75% or more** of the limit used, not exceeded, and not projected to exceed (or fewer than 7 days have passed). |

**Precedence per category:** `BUDGET_EXCEEDED` > `PROJECTED_OVERSPEND` > `BUDGET_NEAR_LIMIT`.

**Do not recompute:** `percentageUsed`, `projectedAmount`. Don't re-derive alert types or severities. Report them as given.

---

## 4. `GET_TOP_EXPENSES`

**Data:** `{"startDate": "YYYY-MM-DD", "endDate": "YYYY-MM-DD", "limit": number|null, "category": string|null, "categoryId": number|null}`
- **Required:** `startDate`, `endDate`. Resolve periods like "this month" or "last month" from CURRENT_DATE.
- **Optional:** `limit` (defaults to 5, maximum 20), `category` (name) **or** `categoryId` to filter by one category.

**When to use:** "what were my biggest expenses this month?", "top 10 purchases last month", "largest food expenses in September".

**Returns:** `TopExpensesResponse`

| Field | Meaning |
|---|---|
| `startDate`, `endDate` | the period searched |
| `categoryName` | the category filtered on; **null = all categories** |
| `requestedLimit` | how many were asked for (5 if the user didn't say) |
| `appliedLimit` | how many were actually fetched at most |
| `capped` | **true = the request asked for more than 20.** Only 20 were returned. Tell the user the list is limited to the top 20. |
| `expenses` | the largest expenses, **largest amount first** (ties: most recent first). May contain fewer than `appliedLimit` if there aren't that many; **empty = no expenses in the period**. Each item has `id`, `title`, `amount`, `expenseDate`, `paymentMethod`, `notes`, `categoryId`, `categoryName`, `createdAt`, `updatedAt`. |
| `totalInPeriod` | total of **all** matching expenses in the period, not just the ones listed |

**Do not recompute:** `totalInPeriod`. Don't sum the listed expenses and present that as the period total. It covers every expense, not just the top ones.

---

## 5. `GET_SPENDING_TREND`

**Data:** `{"months": number|null, "category": string|null, "categoryId": number|null}`
- **Required:** none.
- **Optional:** `months` (defaults to 6, maximum 12; counts the current month), `category` (name) **or** `categoryId` to look at one category.

**When to use:** "is my spending going up?", "how has my spending changed over the last few months?", "food spending trend this year", "show my monthly spending".

**Returns:** `SpendingTrendResponse`

| Field | Meaning |
|---|---|
| `requestedMonths` | months asked for (6 if the user didn't say) |
| `appliedMonths` | months actually returned |
| `capped` | **true = the request asked for more than 12.** Only 12 were returned. Tell the user. |
| `categoryName` | category analysed; **null = all categories** |
| `points` | one entry per month, **oldest first**, ending with the current month. Each entry is `{month, year, totalAmount, partial}`. |
| `points[].partial` | **true = the current month, still in progress.** Its `totalAmount` covers the 1st through today only. **Never treat it as a full month or compare it directly against full months.** |
| `averageMonthly` | average of the **completed** months only (the partial month is excluded). **Null when there are no completed months** (i.e. `months` = 1). |
| `trend` | overall direction, see below |
| `changePercentage` | last completed month vs. the average of the completed months before it, in %. Positive = up, negative = down. **Null for `INSUFFICIENT_DATA`, and for `INCREASING` when earlier months had zero spending.** |

**Trend values:**

| `trend` | Meaning |
|---|---|
| `INCREASING` | last completed month is **more than 10% above** the average of the completed months before it, or earlier months had zero spending and the last one didn't (then `changePercentage` is null) |
| `DECREASING` | last completed month is **more than 10% below** that average |
| `STABLE` | within **±10%** (inclusive), or zero spending throughout |
| `INSUFFICIENT_DATA` | fewer than **2 completed months** in the window, so there's no trend to report. Say so instead of guessing. |

The trend uses **completed months only**. The current partial month never affects `trend`, `changePercentage` or `averageMonthly`.

**Do not recompute:** `averageMonthly`, `trend`, `changePercentage`. Don't derive a trend from the raw points, especially not by including the partial month.
