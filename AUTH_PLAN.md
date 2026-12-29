# Auth fix plan: take the user id from the JWT, not `?userId=`

Scope: backend only (`Backend/smart-spend`). Nothing under `Frontend/` is touched.
Status: implemented. Kept as a record of the change; the sections below describe the code before it.

---

## 1. Endpoints that take `@RequestParam Long userId` (28)

| Controller | Endpoints |
|---|---|
| `ExpenseController` (8) | `POST /api/expenses`, `GET /api/expenses/{expenseId}`, `GET /api/expenses`, `GET /api/expenses/search`, `GET /api/expenses/category/{categoryId}`, `GET /api/expenses/date-range`, `PUT /api/expenses/{expenseId}`, `DELETE /api/expenses/{expenseId}` |
| `IncomeController` (7) | `POST /api/incomes`, `GET /api/incomes/{incomeId}`, `GET /api/incomes`, `GET /api/incomes/search`, `GET /api/incomes/date-range`, `PUT /api/incomes/{incomeId}`, `DELETE /api/incomes/{incomeId}` |
| `BudgetController` (7) | `POST /api/budgets`, `GET /api/budgets/{budgetId}`, `GET /api/budgets`, `GET /api/budgets/month`, `GET /api/budgets/category`, `PUT /api/budgets/{budgetId}`, `DELETE /api/budgets/{budgetId}` |
| `SavingGoalController` (5) | `POST /api/saving-goals`, `GET /api/saving-goals/{savingGoalId}`, `GET /api/saving-goals`, `PUT /api/saving-goals/{savingGoalId}`, `DELETE /api/saving-goals/{savingGoalId}` |
| `DashboardController` (1) | `GET /api/dashboard` |

These controllers don't take a client user id: `AuthController` (public register/login), `CategoryController` (global categories) and `AiController` (already reads the JWT).

---

## 2. How each controller will get the user id

`AiController` uses `@AuthenticationPrincipal Jwt jwt` and then `Long.valueOf(jwt.getSubject())`. That works because
`CustomJwtAuthenticationConverter` returns a `JwtAuthenticationToken` whose principal is the `Jwt`. The converter has
already checked that the subject is numeric and that the user exists. Copying those two lines into 28 methods would be noisy.

**Proposal:** add one small annotation in the `security` package:

```java
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal(expression = "T(java.lang.Long).valueOf(subject)")
public @interface CurrentUserId {
}
```

Each controller then swaps `@RequestParam Long userId` for `@CurrentUserId Long userId`. Nothing else in the method
changes, and the service calls stay identical.

Why this option:
- It is the same mechanism `AiController` uses (`@AuthenticationPrincipal` on the JWT), just applied once. Spring
  Security supports it as a meta-annotation out of the box, so there's no argument resolver to register and no config change.
- It's one small file.
- Every signature shows clearly where the id comes from.

`AiController` stays as it is, because it also reads the `email` claim for logging.
The `@param userId` Javadoc lines will be updated to say the id comes from the authenticated token.

The `userId` parameter is removed outright, not kept as optional. The frontend still sends `?userId=`, and Spring will
ignore the unused parameter.

---

## 3. Ownership audit

Every method that takes a record id loads the record **through the user**, and does so before reading or changing anything:

| Service | Methods | Lookup |
|---|---|---|
| `ExpenseServiceImpl` | `getExpenseById`, `updateExpense`, `deleteExpense` | `getUserExpense` → `expenseRepository.findByIdAndUserId` |
| `IncomeServiceImpl` | `getIncomeById`, `updateIncome`, `deleteIncome` | `getUserIncome` → `incomeRepository.findByIdAndUserId` |
| `BudgetServiceImpl` | `getBudgetById`, `updateBudget`, `deleteBudget` | `getUserBudget` → `budgetRepository.findByIdAndUserId` |
| `SavingGoalServiceImpl` | `getSavingGoalById`, `updateSavingGoal`, `deleteSavingGoal` | `getUserSavingGoal` → `savingGoalRepository.findByIdAndUserId` |

- All four `findByIdAndUserId` methods are Spring Data derived queries. The custom `@Query` sums and lists in
  `ExpenseRepository` and `IncomeRepository` all filter on `user.id = :userId`.
- Updates load the owned record first and only then resolve the category, so ownership is checked before anything else.
- The MapStruct mappers (`ExpenseMapper`, `IncomeMapper`, `BudgetMapper`, `SavingGoalMapper`) ignore `id` and `user`
  on both create and update, so a request body can't reassign a record to another user.
- Lists, search, date-range, category, the budget month and category-and-month lookups, the duplicate-budget check
  (`existsByUserIdAndCategoryIdAndMonthAndYear`), `DashboardServiceImpl`, and the `FinancialAnalysisServiceImpl` methods
  are all filtered by `userId`.

**Result: nothing loads a record by id alone. No service or repository changes are needed.**

**Not-found vs not-yours:** these already look the same. There's one query, so both cases throw the same
`RuntimeException("<Record> not found with id: X")`. There's no `@ControllerAdvice`, so both cases become an identical
default 500 response, and the exception message isn't included by default. Error handling is not changed in this task.
Returning 404 would be a reasonable follow-up.

---

## 4. Other places that trust a client-supplied user id

- **Request bodies:** none. No DTO in `api/request` has a user or userId field.
- **Path variables:** none carry a user id. Only record ids and `categoryId` appear, and categories are global.
- **`AiActionDispatcher`:** it gets `userId` from `AiController`, which reads the JWT subject. AI-extracted `data` never
  supplies a user id, and every record lookup goes through the same user-scoped service methods above.
- **Auditing:** `common/AuditConfig` reads `createdBy`/`updatedBy` from the JWT subject.

That leaves the 28 `@RequestParam`s as the only hole.

---

## Files to touch in stage 2

- **New:** `src/main/java/com/shayan/smart_spend/security/CurrentUserId.java`
- **Edited:** `ExpenseController`, `IncomeController`, `BudgetController`, `SavingGoalController`, `DashboardController`.
  Only the `userId` parameter annotation and its Javadoc change in each.
- **No changes:** services, repositories, `SecurityConfig`, the AI package, the prompts, or anything under `Frontend/`.

## Stage 2 deliverables

- Implement the changes above and run `./mvnw -q compile`.
- List the changed files.
- Write a manual Postman test: log in as `ali@example.com` and `shayan@example.com` (seed password `password123`), get
  each user's real record ids from their own list calls, then try to read, update and delete the other user's expense,
  income, budget and goal by id, plus a list call with `?userId=` pointing at the other user.
  Expected: none of these return or change the other user's data.
