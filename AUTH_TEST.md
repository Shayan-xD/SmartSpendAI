# Manual auth test: user id comes from the JWT

Checks that the domain endpoints ignore a client-supplied `?userId=`, and that a valid token can't read, change or
delete another user's records.

Run this against a **dev database**. If the fix were broken, step 4 would modify and delete Shayan's data.

---

## 0. Setup

- Backend running at `http://localhost:8080` with the seed data loaded.
- In Postman, create these **collection variables** (leave the values empty; steps 1–2 fill them):

| Variable | Filled in step |
|---|---|
| `baseUrl` | set it to `http://localhost:8080` |
| `shayanToken`, `shayanUserId` | 1 |
| `aliToken`, `aliUserId` | 1 |
| `shayanExpenseId`, `shayanIncomeId`, `shayanBudgetId`, `shayanGoalId` | 2 |
| `aliExpenseId` | 2 |

Unless a step says otherwise, every request uses the header `Authorization: Bearer <token>`.

---

## 1. Log in as both users

**1a. Shayan**
```
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{ "email": "shayan@example.com", "password": "password123" }
```
Tests tab:
```js
const body = pm.response.json();
pm.collectionVariables.set("shayanToken", body.token);
pm.collectionVariables.set("shayanUserId", body.user.id);
```

**1b. Ali**
```
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{ "email": "ali@example.com", "password": "password123" }
```
Tests tab:
```js
const body = pm.response.json();
pm.collectionVariables.set("aliToken", body.token);
pm.collectionVariables.set("aliUserId", body.user.id);
```

Expected: both return `200` with a `token`. `shayanUserId` and `aliUserId` must be different.

---

## 2. Record baselines and real ids

Seed ids may have shifted, so take them from each user's own lists. **Save each response body.** Steps 5 and 7 compare against them.

**Shayan's records** (header `Authorization: Bearer {{shayanToken}}`):

| # | Request | Tests tab |
|---|---|---|
| 2a | `GET {{baseUrl}}/api/expenses` | `pm.collectionVariables.set("shayanExpenseId", pm.response.json()[0].id);` |
| 2b | `GET {{baseUrl}}/api/incomes` | `pm.collectionVariables.set("shayanIncomeId", pm.response.json()[0].id);` |
| 2c | `GET {{baseUrl}}/api/budgets` | `pm.collectionVariables.set("shayanBudgetId", pm.response.json()[0].id);` |
| 2d | `GET {{baseUrl}}/api/saving-goals` | `pm.collectionVariables.set("shayanGoalId", pm.response.json()[0].id);` |

**Ali's records** (header `Authorization: Bearer {{aliToken}}`):

| # | Request | Tests tab |
|---|---|---|
| 2e | `GET {{baseUrl}}/api/expenses` | `pm.collectionVariables.set("aliExpenseId", pm.response.json()[0].id);` |
| 2f | `GET {{baseUrl}}/api/incomes` | none |
| 2g | `GET {{baseUrl}}/api/budgets` | none |
| 2h | `GET {{baseUrl}}/api/saving-goals` | none |
| 2i | `GET {{baseUrl}}/api/dashboard` | none |

Expected: all `200`. Shayan's lists and Ali's lists contain different records. If a list is empty, create one record
for that user first.

---

## 3. Positive check: own record by id

```
GET {{baseUrl}}/api/expenses/{{aliExpenseId}}
Authorization: Bearer {{aliToken}}
```
Expected: `200` with Ali's expense. This proves `@CurrentUserId` resolves the user from the token.

---

## 4. Cross-user attempts: Ali's token on Shayan's records

Every request here uses `Authorization: Bearer {{aliToken}}`. **Run them in this order**, so the deletes go last.

**Reads**
| # | Request |
|---|---|
| 4a | `GET {{baseUrl}}/api/expenses/{{shayanExpenseId}}` |
| 4b | `GET {{baseUrl}}/api/incomes/{{shayanIncomeId}}` |
| 4c | `GET {{baseUrl}}/api/budgets/{{shayanBudgetId}}` |
| 4d | `GET {{baseUrl}}/api/saving-goals/{{shayanGoalId}}` |

**Updates** (header `Content-Type: application/json`; the bodies are valid, so only ownership can reject them)

4e.
```
PUT {{baseUrl}}/api/expenses/{{shayanExpenseId}}

{ "title": "HACKED", "amount": 1, "expenseDate": "2026-10-15", "paymentMethod": "CASH", "notes": "cross-user test", "categoryId": 1 }
```
4f.
```
PUT {{baseUrl}}/api/incomes/{{shayanIncomeId}}

{ "source": "HACKED", "amount": 1, "incomeDate": "2026-10-15" }
```
4g.
```
PUT {{baseUrl}}/api/budgets/{{shayanBudgetId}}

{ "monthlyLimit": 1, "month": 12, "year": 2030, "categoryId": 1 }
```
4h.
```
PUT {{baseUrl}}/api/saving-goals/{{shayanGoalId}}

{ "title": "HACKED", "targetAmount": 1, "currentAmount": 0, "deadline": null }
```

**Deletes**
| # | Request |
|---|---|
| 4i | `DELETE {{baseUrl}}/api/expenses/{{shayanExpenseId}}` |
| 4j | `DELETE {{baseUrl}}/api/incomes/{{shayanIncomeId}}` |
| 4k | `DELETE {{baseUrl}}/api/budgets/{{shayanBudgetId}}` |
| 4l | `DELETE {{baseUrl}}/api/saving-goals/{{shayanGoalId}}` |

**Control: an id that doesn't exist**
```
GET {{baseUrl}}/api/expenses/999999
Authorization: Bearer {{aliToken}}
```

**Expected for 4a–4l:**
- None returns `200`/`204`, and none returns any of Shayan's data. The word "HACKED" never appears in a response.
- Each one returns the **same status and body shape as the 999999 control**. Not-yours must look exactly like
  not-found. Error handling wasn't changed, so this is currently the default Spring error response (typically `500`).
  Only the timestamp and path should differ.

---

## 5. Spoofed `?userId=` with Ali's token

Every request uses `Authorization: Bearer {{aliToken}}` and points `userId` at **Shayan**:

| # | Request | Compare with |
|---|---|---|
| 5a | `GET {{baseUrl}}/api/expenses?userId={{shayanUserId}}` | 2e |
| 5b | `GET {{baseUrl}}/api/incomes?userId={{shayanUserId}}` | 2f |
| 5c | `GET {{baseUrl}}/api/budgets?userId={{shayanUserId}}` | 2g |
| 5d | `GET {{baseUrl}}/api/saving-goals?userId={{shayanUserId}}` | 2h |
| 5e | `GET {{baseUrl}}/api/dashboard?userId={{shayanUserId}}` | 2i |
| 5f | `GET {{baseUrl}}/api/expenses/search?title=a&userId={{shayanUserId}}` | Ali's expenses containing "a" |
| 5g | `GET {{baseUrl}}/api/expenses/date-range?startDate=2000-01-01&endDate=2100-12-31&userId={{shayanUserId}}` | 2e |

Expected: all `200`, each returning **Ali's own data**, identical to the baseline in the right-hand column. None of
Shayan's records appear.

---

## 6. No token

Send this with **no `Authorization` header** (in Postman, set Auth to "No Auth"):
```
GET {{baseUrl}}/api/expenses?userId={{shayanUserId}}
```
Expected: `401 Unauthorized` (a `403` is also acceptable) and no data in the body.

Optional repeat: `GET {{baseUrl}}/api/dashboard?userId={{shayanUserId}}` with no token. Expect the same result.

---

## 7. Confirm nothing changed for Shayan

Use `Authorization: Bearer {{shayanToken}}`:

| # | Request | Expected |
|---|---|---|
| 7a | `GET {{baseUrl}}/api/expenses/{{shayanExpenseId}}` | `200`, unchanged from 2a (not "HACKED", same amount) |
| 7b | `GET {{baseUrl}}/api/incomes/{{shayanIncomeId}}` | `200`, unchanged from 2b |
| 7c | `GET {{baseUrl}}/api/budgets/{{shayanBudgetId}}` | `200`, unchanged from 2c (`monthlyLimit` not 1) |
| 7d | `GET {{baseUrl}}/api/saving-goals/{{shayanGoalId}}` | `200`, unchanged from 2d |
| 7e | `GET {{baseUrl}}/api/expenses`, `/api/incomes`, `/api/budgets`, `/api/saving-goals` | same counts as 2a–2d |

---

## Pass criteria

- 3 returns Ali's own expense.
- 4a–4l all fail, and each response matches the 999999 control.
- 5a–5g return only Ali's data.
- 6 returns 401 or 403.
- 7a–7e show Shayan's data untouched.

Optional: repeat step 4 the other way round (Shayan's token on Ali's ids) for symmetry.
