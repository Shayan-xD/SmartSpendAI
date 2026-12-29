# SmartSpend AI — Project Overview

> Read-only analysis of the workspace as of 2026-10-15. Everything below comes from the code and files in this folder. Where something could not be confirmed from the code alone, it is marked **(unverified)**.

Workspace layout:

```
SmartSpendAI/
├── Backend/smart-spend/          Spring Boot 4.1 API (Java 21, Maven) — no git repo
├── Frontend/smartspend/          React Native 0.87 app — own git repo, 1 commit; all app code is untracked
├── Design/stitch_smartspend_ai_personal_finance/   5 HTML/PNG mockups + "Luminous Finance" design system
├── requirments.docx              Requirements & development workflow (filename is misspelled)
├── connect-phone-to-app.txt      adb-over-Wi-Fi dev workflow notes
└── .github/modernize/java-upgrade/  Tooling hook scripts (a Copilot/AppMod "java-upgrade" helper), not app code
```

---

## 1. Purpose

SmartSpend AI is a **personal expense and budget manager for mobile**, aimed at individual users (amounts are formatted in PKR, `Rs.`, so the target is Pakistan-based users).

It is meant to answer: *where is my money going, am I within budget, how are my savings goals progressing?* Its distinguishing feature is a **natural-language assistant**: the user types things like "Bought pizza for Rs. 1200" or "How much did I spend on food this month?", and the backend turns that into real CRUD or analytics operations.

The design philosophy (spelled out in `Backend/.../resources/Project-Context`) is that the AI is **only an input/interpretation layer**: "AI understands. Dispatcher routes. Services decide. Repositories persist. Database stores truth. Response AI communicates."

---

## 2. Requirements vs. reality

Source: `requirments.docx` (phases 1–9 plus final deliverables).

| Requirement | Status | Notes |
|---|---|---|
| **Phase 1 – Setup**: Spring Boot, React Native, PostgreSQL, Flyway | ✅ Done | |
| Phase 1 – Swagger | ❌ Missing | No springdoc/Swagger dependency or config in `pom.xml` |
| Phase 1 – Git repository | ⚠️ Partial | Backend has no git repo. Frontend repo has one template commit; `src/`, `App.jsx` are untracked |
| **Phase 2 – Auth**: register, login, JWT, password hashing | ✅ Done | RSA-signed JWT, BCrypt |
| Phase 2 – User profile | ❌ Missing | `UserService` exists but no controller/endpoint; no profile screen |
| **Phase 3 – Categories**: predefined, fetch all | ✅ Done | 7 seeded categories; `GET /api/categories` (frontend hardcodes the list instead of calling it) |
| **Phase 4 – Expenses**: CRUD, search, filter by category/date | ✅ Backend / ⚠️ Frontend | All endpoints exist. Frontend is **read-only list** with client-side category/date filters; no add/edit/delete UI (`deleteExpenseApi` defined but unused) |
| **Phase 5 – Income**: CRUD | ✅ Backend / ❌ Frontend | No income screen or API module in the app; income only via AI chat |
| **Phase 6 – Dashboard**: totals, balance, recent tx, expense by category, monthly summary | ⚠️ Partial | Backend returns all of it (current month). App shows net savings, income/expense totals, budget overview, goals, recent tx — but **does not render `categorySpending`**; the "sparkline" is hardcoded decorative bars |
| **Phase 7 – Budgets**: create, update, remaining, progress, warning when exceeded | ⚠️ Partial | Backend complete. App shows progress + SAFE/WARNING/OVER badges; create/update only via AI chat |
| **Phase 8 – Saving goals**: create, update progress, completion % | ⚠️ Partial / buggy | Backend CRUD exists, but `completionPercentage` is **always null** in `SavingGoalResponse` (see §9), so the Goals screen shows 0% for every goal. No create/update UI |
| **Phase 9.1 – NL expense entry** ("Bought pizza for Rs.1200" → extract → **user confirms** → save) | ⚠️ Partial | Extraction + save works, but **there is no confirmation step**; it saves directly. Also requires a payment method, which the prompt forbids inferring, so most first attempts come back asking "how did you pay?" |
| **Phase 9.2 – Financial chat** | ✅ Done | Two-stage LLM pipeline + dispatcher with ~40 actions |
| **Phase 9.3 – Monthly spending insights** (summary, overspending, recommendations, saving suggestions) | ❌ Missing | No scheduled job or insights endpoint. The Budgets screen's "Budget Insights" card is client-side arithmetic, not AI |
| Final: Charts and analytics | ⚠️ Minimal | Progress bars and SVG goal rings only; no charting library |
| Testing | ❌ Essentially none | One `contextLoads` test (backend), one render test (frontend) |
| Deployment | ❌ Not started | No Dockerfile, no env-based config, no prod profile (see §8) |
| Optional enhancements (OCR, push, PDF, Excel, dark mode, multi-currency) | — | Not started. The app is dark-only by design |

**Extras beyond the requirements:** multi-turn AI conversation memory, financial comparisons (period vs period), affordability check, budget analysis, saving-goal analysis, audit columns (`created_by`/`updated_by`).

---

## 3. Structure

### Backend — `Backend/smart-spend/src/main/java/com/shayan/smart_spend/`

```
SmartSpendApplication.java     @SpringBootApplication + @EnableJpaAuditing
ai/                            AI subsystem (self-contained)
  AiConfig                     ChatClient bean
  api/request/AiExpenseData    (unused)
  api/response/AiActionResponse, AiActionResult
  controller/AiController      GET /api/ai/chat
  entity/                      AiConversationEntity, AiMessageEntity, MessageRole, AiActionStatus
  prompt/AiSystemPrompt        extraction prompt (239 lines)
  prompt/AiResponseSystemPrompt response prompt (919 lines)
  repository/                  AiConversationRepository, AiMessageRepository
  service/AiActionDispatcher   action → domain service router (1060 lines)
  service/serviceimpl/AiServiceImpl, AiConversationServiceImpl
api/request/                   10 request records (Create/Update × Expense/Income/Budget/SavingGoal, Login, Register)
api/response/                  16 response records
common/                        BaseAuditEntity, AuditConfig (AuditorAware from JWT subject)
config/JacksonConfig           Jackson 2 ObjectMapper + JavaTimeModule
controller/                    Auth, Budget, Category, Dashboard, Expense, Income, SavingGoal
entity/                        User, Category, Expense, Income, Budget, SavingGoal, enumarated/PaymentMethod
mapper/                        MapStruct mappers (6)
repository/                    Spring Data JPA repos (6)
security/                      SecurityConfig, JwtConfig, JwtService(Impl), CustomJwtAuthenticationConverter, CustomUserDetailsService
service/ + service/serviceimpl/ interface + impl per domain, plus FinancialAnalysisService, DashboardService, UserService
```

Resources: `application.yaml`, `db/migration/V1__create_smartspend_tables.sql`, `db/seed/V2__seed_data.sql`, `keys/private_key.pem` + `public_key.pem`, and two prose files (`Project-Context`, `System-prompt-problem`) that are developer notes/LLM briefings, not loaded by the app.

### Frontend — `Frontend/smartspend/`

```
index.js → App.jsx             AuthProvider > RootNavigator + <Toast/>
src/api/client.js              fetch wrapper (BASE_URL hardcoded), JSON, Bearer token
src/api/{auth,dashboard,expenses,budgets,savingGoals,ai}.js
src/context/AuthContext.jsx    token + user in state and AsyncStorage
src/navigation/RootNavigator   token ? AppNavigator : AuthNavigator
src/navigation/AuthNavigator   Stack: Login, Register
src/navigation/AppNavigator    Stack: MainTabs, Chat (modal-style slide from bottom)
                               MainTabs = Bottom tabs: Dashboard, Expenses, Budgets, Goals
src/screens/                   Login, Register, Dashboard, Expenses, Budgets, Goals, Chat
src/theme/colors.js            palette copied from the design system
```

Every main tab has a floating ✦ button that opens `Chat`. The template `App.tsx` was deleted and replaced with `App.jsx`; screens are plain JS/JSX despite TypeScript config being present.

### How they connect

The app calls the REST API over plain HTTP at a hardcoded LAN IP (`http://192.168.2.19:8080`, in both `src/api/client.js` and `src/api/ai.js`). Login/register return `{ token, user: {id, name, email} }`; the app stores both and sends `Authorization: Bearer <token>` **plus `?userId=<user.id>`** on every data call. The chat screen calls `GET /api/ai/chat?message=...` and receives plain text.

`connect-phone-to-app.txt` documents the dev loop: `adb connect 192.168.2.17:5555`, `adb reverse tcp:8081 tcp:8081` (Metro only — the API goes to the LAN IP directly), `npm start`.

### Design folder

`Design/stitch_smartspend_ai_personal_finance/` holds Google Stitch exports: `DESIGN.md` ("Luminous Finance": dark tonal layering, teal primary `#00C896`/`#42e5b0`, Inter + JetBrains Mono for numbers, 4px grid, thin progress bars, goal rings) and 5 mockups (AI assistant, budgets, dashboard, expenses, saving goals) as `code.html` + `screen.png`.

The app follows the mockups closely in layout and colors. Differences:
- No custom fonts (Inter/JetBrains Mono not bundled).
- Mockups show a side drawer (History, Reports, Linked Accounts, Help, Settings), "Create New Goal", and an inline budget card in chat replies; none of these are implemented.
- The "End-to-End Encrypted Session" badge was copied from the mockup into `ChatScreen`, but it isn't true: traffic is plain HTTP.

---

## 4. Tech stack

| Layer | Technology | Version (from config) |
|---|---|---|
| Backend language | Java | 21 |
| Framework | Spring Boot (`spring-boot-starter-webmvc`, data-jpa, security, oauth2-resource-server, validation, flyway) | 4.1.0 |
| AI | Spring AI `spring-ai-starter-model-openai` (OpenAI-compatible client) pointed at **Groq**, model `openai/gpt-oss-120b`, temperature 0.2 | BOM 2.0.0 |
| DB | PostgreSQL (`localhost:5432/smart-spend`) | driver from Boot BOM |
| Migrations | Flyway (+ `flyway-database-postgresql`) | from Boot BOM |
| Auth | Spring Security OAuth2 Resource Server; Nimbus JWT encoder/decoder with RSA key pair; BCrypt | |
| Mapping | MapStruct 1.6.3, Lombok, `lombok-mapstruct-binding` 0.2.0 | |
| JSON | Jackson 2 (`com.fasterxml`) + JSR-310 module, explicitly added | |
| Build | Maven wrapper; jar at `target/smart-spend-0.0.1-SNAPSHOT.jar` (built 2026-08-25) | |
| Mobile | React Native (New Architecture on, Hermes on) | 0.87.0 |
| React | React | 19.2.3 |
| Navigation | `@react-navigation/native` / `native-stack` / `bottom-tabs` | 7.x |
| Storage | `@react-native-async-storage/async-storage` | 3.1.1 |
| UI libs | `react-native-svg` (goal rings), `react-native-toast-message`, `react-native-safe-area-context`, `react-native-screens` | |
| Tooling | Jest 29, ESLint 8, Prettier 2.8.8, TypeScript 6 (configured, unused by app code) | Node ≥ 22.11 |

Requirements doc says "OpenAI API (or Ollama)"; code uses Groq via the OpenAI-compatible API. `System-prompt-problem` mentions "Gemini/Groq".

---

## 5. Features by area

### Auth
- `POST /api/auth/register` — `AuthController` → `AuthServiceImpl.register`: rejects duplicate email, BCrypt-hashes, saves, returns JWT + user.
- `POST /api/auth/login` — authenticates via `AuthenticationManager` + `CustomUserDetailsService`, returns JWT + user.
- JWT: subject = user id, claim `email`, 24h expiry (`JwtServiceImpl`). No refresh token, no logout on the server.
- Screens: `LoginScreen`, `RegisterScreen`; session persisted in `AuthContext` (AsyncStorage keys `smartspend_token`, `smartspend_user`). Logout button on Dashboard.

### Categories
- `GET /api/categories`, `GET /api/categories/{id}` — `CategoryController`/`CategoryServiceImpl`. Read-only; seeded in V2.
- Frontend hardcodes the 7 names/icons/colors in several screens.

### Expenses
- `ExpenseController` `/api/expenses`: `POST`, `GET`, `GET /{id}`, `GET /search?title=`, `GET /category/{categoryId}`, `GET /date-range?startDate&endDate`, `PUT /{id}`, `DELETE /{id}` (all with `?userId=`).
- `ExpenseServiceImpl`; `ExpenseRepository` also holds the aggregate queries (sum, sum by category, category grouping).
- `ExpensesScreen`: fetches all, filters client-side by category chips and date chips (All / This Month / Last Month / This Year), paginates 10/page client-side.

### Income
- `IncomeController` `/api/incomes`: `POST`, `GET`, `GET /{id}`, `GET /search?source=`, `GET /date-range`, `PUT /{id}`, `DELETE /{id}`.
- No frontend screen.

### Budgets
- `BudgetController` `/api/budgets`: `POST`, `GET`, `GET /{id}`, `GET /month?month&year`, `GET /category?categoryId&month&year`, `PUT /{id}`, `DELETE /{id}`.
- `BudgetServiceImpl` enriches responses with `amountSpent`/`remainingAmount` computed from expenses in that month+category (except on create; see §9). Unique per (user, category, month, year).
- `BudgetsScreen`: month chips, total budget/spent, per-category progress with SAFE (<75%) / WARNING (≥75%) / OVER (≥100%), and a local "insights" card.

### Saving goals
- `SavingGoalController` `/api/saving-goals`: `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`.
- `GoalsScreen`: All / In Progress / Completed filters, SVG ring per goal, remaining amount. Reads `completionPercentage`, which is always null (bug).

### Dashboard and analytics
- `GET /api/dashboard?userId=` → `DashboardServiceImpl`: current-month `FinancialSummary` (income, expenses, net savings), `BudgetOverview` (sum of this month's budgets), `categorySpending`, `savingGoals` analysis (with correct percentages), and 5 most recent transactions (expenses + incomes merged in memory).
- `FinancialAnalysisServiceImpl`: summary, category spending (all / one), compare expenses, compare income, budget analysis, saving-goal analysis, affordability. **Only reachable through the AI dispatcher** (and partly via the dashboard); there is no REST endpoint for the analysis methods.

### AI assistant
- `GET /api/ai/chat?message=` → `AiController` (user id from JWT subject — the **only** controller that does this) → `AiServiceImpl.process`.
- `ChatScreen`: local message list (starts with a welcome message; server history isn't loaded), typing indicator, 500-char limit.

---

## 6. Architecture

### Backend layering
`Controller → Service (interface + impl) → Repository (Spring Data JPA) → PostgreSQL`, with request/response **records** as DTOs and MapStruct for entity↔DTO. Services are `@Transactional(readOnly = true)` at class level, with `@Transactional` on writes. Entities extend `BaseAuditEntity` (`createdAt/updatedAt/createdBy/updatedBy` via Spring Data auditing; auditor = JWT subject). Hibernate `ddl-auto: none` — the schema is owned by Flyway.

There is **no global exception handler**. Services throw plain `RuntimeException`/`IllegalArgumentException`, which surface as HTTP 500 (or possibly 401 — see §9).

### Security and JWT
- `SecurityConfig`: CSRF off, stateless, `permitAll` for `/api/auth/register` and `/api/auth/login`, everything else authenticated; OAuth2 resource server with JWT.
- `JwtConfig`: loads PKCS#8 private key and X.509 public key PEMs from `classpath:keys/` and builds `NimbusJwtEncoder`/`NimbusJwtDecoder` (RS256).
- `CustomJwtAuthenticationConverter`: parses subject as a numeric user id, checks the user exists, returns a `JwtAuthenticationToken` with the email as name and **no authorities**.
- **Critical gap:** the token proves *who* the caller is, but every domain controller trusts a client-supplied `?userId=` parameter instead of the token's subject (details in §9).

### AI integration layer (two-stage pipeline)

```
GET /api/ai/chat?message=…  (JWT → userId)
 └─ AiServiceImpl.process(userId, message)
     1. AiConversationService.getOrCreateConversation(userId)   — one conversation per user (DB-enforced)
     2. load ALL prior messages, map to Spring AI UserMessage/AssistantMessage
     3. system = AiSystemPrompt with {{CURRENT_DATE}} replaced (server LocalDate.now())
     4. chatClient…call().entity(AiActionResponse.class)          — extraction LLM → {action, data}
     5. AiActionDispatcher.dispatch(userId, response)              — switch on action → domain service → AiActionResult{status, message, data}
     6. build context "User's latest message / Backend action / Backend result(JSON)"
     7. chatClient with AiResponseSystemPrompt                     — response LLM → natural text
     8. save USER message, save ASSISTANT message (sequence numbers)
     9. return plain String
```

- **Extraction prompt** (`AiSystemPrompt`): JSON-only output contract, never invent IDs, use history for follow-ups ("Parameter Completion"), the 7 canonical categories with synonyms, payment method must stay null unless stated, date rules relative to `CURRENT_DATE`, and a per-action field spec for all dispatcher actions plus an `UNKNOWN` fallback.
- **Dispatcher** (`AiActionDispatcher`): ~40 actions — expense (8), income (7), budget (7), saving goal (5), category (2), analysis (8). Converts the loose `Map<String,Object>` into typed request records (`getRequiredString/BigDecimal/Long/Integer/Date` helpers), resolves categories by name (`findByNameIgnoreCase`), and parses `PaymentMethod`. Missing or invalid fields throw `IllegalArgumentException`, which maps to `NEEDS_INPUT` (the response LLM then asks the user). Any other `RuntimeException` becomes a generic `ERROR`. Unknown actions, including `UNKNOWN`, return `ERROR "I don't know how to handle that request yet."`
- **Response prompt** (`AiResponseSystemPrompt`, 919 lines): treat the backend result as the source of truth, never recompute numbers, `Rs. X,XXX` formatting, friendly dates and enums, per-response-type guidance, how to ask for missing info, and no internal jargon.
- The two prose files in `resources/` describe a known problem: the extraction prompt became example-heavy. The current `AiSystemPrompt` already looks like the rules-based rewrite they ask for. The 919-line response prompt is still very large.

### Frontend → API
- `apiRequest(endpoint, options, token)` in `client.js`: prefixes the hardcoded `BASE_URL`, sets JSON headers and Bearer token, throws `Error(error.message)` on non-2xx, returns `response.json()`.
- `ai.js` bypasses the wrapper because the response is text.
- No 401 handling, no token-expiry detection, no retry, no request timeout.

### Navigation
```
RootNavigator (NavigationContainer)
├─ loading → spinner
├─ no token → AuthNavigator (native stack): Login ⇄ Register
└─ token → AppNavigator (native stack)
     ├─ MainTabs (bottom tabs): Dashboard | Expenses | Budgets | Goals   (emoji icons)
     └─ Chat (slide_from_bottom), reached from the ✦ FAB on every tab
```

---

## 7. Data model

```
users 1───* expenses *───1 categories
  │  1───* incomes                │
  │  1───* budgets *──────────────┘
  │  1───* saving_goals
  └─ 1───1 ai_conversations 1───* ai_messages
```

| Table / Entity | Key fields | Constraints |
|---|---|---|
| `users` / `UserEntity` | name(100), email(255, unique), password (BCrypt) | |
| `categories` / `CategoryEntity` | name(100, unique) | global, not per-user |
| `expenses` / `ExpenseEntity` | title, amount NUMERIC(12,2), expense_date, payment_method (enum string), notes TEXT | FK user, FK category (both NOT NULL) |
| `incomes` / `IncomeEntity` | source, amount, income_date | FK user |
| `budgets` / `BudgetEntity` | monthly_limit, month, year | FK user, FK category, **UNIQUE(user_id, category_id, month, year)** |
| `saving_goals` / `SavingGoalEntity` | title, target_amount, current_amount (NOT NULL DEFAULT 0), deadline (nullable) | FK user |
| `ai_conversations` | user_id, timestamps | **UNIQUE(user_id)**, ON DELETE CASCADE |
| `ai_messages` | role (CHECK USER/ASSISTANT), content TEXT, sequence_number | UNIQUE(conversation_id, sequence_number), ON DELETE CASCADE, 2 indexes |

All domain tables have `created_at`, `updated_at`, `created_by`, `updated_by`. `PaymentMethod` enum: CASH, DEBIT_CARD, CREDIT_CARD, BANK_TRANSFER, MOBILE_WALLET, ONLINE_PAYMENT, OTHER.

Requirements match: the six required tables and their relationships are implemented exactly. Income has no `notes` (the Project-Context file mentions notes, the requirements don't). There are no indexes on `user_id` or date columns in the domain tables.

**Migrations**
- `db/migration/V1__create_smartspend_tables.sql` — full schema (8 tables). Uses `/** */` comments *inside* `CREATE TABLE` column lists. PostgreSQL accepts this, and the test run against the real DB passed.
- `db/seed/V2__seed_data.sql` — 7 categories, 2 users (`shayan@example.com`, `ali@example.com`, password `password123`), and incomes, expenses, budgets and goals dated Aug 2026 – 2027 with hardcoded `user_id` 1/2.
- `spring.flyway.locations: classpath:db/migration,classpath:db/seed`, so **seed data runs in every environment**, including production. `baseline-on-migrate: true`.

---

## 8. Config and deployment readiness

### Configuration (`application.yaml`, single profile)
| Key | Value | Issue |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/smart-spend` | hardcoded |
| `spring.datasource.username/password` | `postgres` / **`<your-db-password>`** | **plaintext DB password in repo** |
| `spring.ai.openai.api-key` | `${GROQ_API_KEY}` | ✅ env var (the only one) |
| `spring.ai.openai.base-url` | `https://api.groq.com/openai/v1;` | **trailing `;`** — looks like a typo that would corrupt the request URL. Spring AI also normally appends `/v1/...` itself, so the `/v1` may be doubled. **(unverified — test against Groq)** |
| `spring.ai.openai.chat.model` | `openai/gpt-oss-120b` | |
| `jwt.private-key/public-key` | `classpath:keys/*.pem` | **RSA private key committed in `src/main/resources/keys/`** and baked into the jar |
| `server.port` | 8080 | |

No `application-{profile}.yaml` files, no `.env`, no externalized secrets apart from `GROQ_API_KEY`. `spring-boot-devtools` is a runtime dependency (excluded from fat jars by default, so low risk).

### Hardcoded values
- Frontend `BASE_URL = 'http://192.168.2.19:8080'` duplicated in `src/api/client.js` and `src/api/ai.js`. The comment next to it ("Android emulator → localhost") is stale.
- Dev phone IP `192.168.2.17` in `connect-phone-to-app.txt`.
- Seed users with a known password.
- Category lists and colors hardcoded in 3 screens.

### Build / Docker
- No Dockerfile, docker-compose, CI config, or deployment scripts anywhere.
- Backend builds with `./mvnw package`. The existing jar is 139 MB.
- Android release build is signed with the **debug keystore** (`android/app/build.gradle` `release.signingConfig signingConfigs.debug`). Package id `com.smartspend`, version 1.0 (1).
- `android:usesCleartextTraffic="${usesCleartextTraffic}"`: the RN Gradle plugin normally enables cleartext only for debug. A release APK talking to an `http://` backend will therefore likely be blocked **(unverified)**.
- iOS project exists (template) but there's no sign it has been built (no Pods).

### Blockers for deployment
1. **Authorization hole** (`?userId=` trusted from the client) — must fix before any public exposure.
2. Secrets in source: DB password, RSA private key. Both need rotating and moving to env vars or a secret store.
3. Seed migration runs everywhere (creates known-password users and fake data in prod).
4. No HTTPS, and the frontend has a hardcoded LAN IP. Needs an env-based API URL plus TLS.
5. Groq base URL typo (if confirmed).
6. No global error handling, so clients get 500s and empty error messages.
7. No containerization or CI. Release APK uses the debug keystore.
8. No version control for the backend. Frontend app code is uncommitted.

---

## 9. Risks and gaps

### Security
| # | Severity | Finding | Where |
|---|---|---|---|
| S1 | **Critical** | **IDOR / broken access control**: every Expense, Income, Budget, SavingGoal and Dashboard endpoint takes `@RequestParam Long userId` and passes it straight to services. Any logged-in user can read, modify or delete any other user's data by changing `userId` (ids are sequential). The JWT subject is ignored everywhere except `AiController`. | all `controller/*Controller.java` except Auth/Category |
| S2 | High | RSA private signing key committed in `src/main/resources/keys/private_key.pem`. Anyone with the repo or jar can mint valid tokens for any user. | `resources/keys/` |
| S3 | High | DB password in plaintext in `application.yaml`. | |
| S4 | High | Seed users with known password `password123` are created by Flyway in every environment. | `db/seed/V2__seed_data.sql` |
| S5 | Medium | `GET_CATEGORIES`/`GET_CATEGORY` in the dispatcher return raw `CategoryEntity`, whose `expenses` and `budgets` collections hold **every user's** expenses and budgets. Serialization will most likely fail on the cyclic graph (Category→Expense→Category). If it ever succeeds, it sends other users' data to the LLM. Should return `CategoryResponse`. | `AiActionDispatcher.getCategories/getCategory` |
| S6 | Medium | AI chat uses **GET** with the user's message in the query string. Messages land in access logs and proxies. `AiController` also logs the full message and the email at INFO. | `AiController`, `src/api/ai.js` |
| S7 | Medium | All traffic is plain HTTP, yet the chat UI claims "End-to-End Encrypted Session". | `ChatScreen.jsx` |
| S8 | Low | No rate limiting on login or AI (cost exposure on Groq). No account lockout. JWT in AsyncStorage (not Keychain/Keystore). | |
| S9 | Low | DTO validation annotations are **not enforced** on domain REST endpoints: only `AuthController` uses `@Valid`. Negative amounts, blank titles and so on are accepted via REST and caught only by DB NOT NULL constraints (as 500s). | domain controllers |

### Bugs
| # | Finding | Where |
|---|---|---|
| B1 | `SavingGoalResponse.completionPercentage` is never set (`@Mapping(target="completionPercentage", ignore = true)`, and the service returns the mapper output directly). The Goals screen shows 0%, "In Progress" for everything, and 0 completed. | `SavingGoalMapper`, `SavingGoalServiceImpl`, `GoalsScreen.jsx` |
| B2 | Creating a saving goal without `currentAmount` (allowed by `SavingGoalCreateRequest` and by the dispatcher) inserts an explicit NULL into a NOT NULL column. The DB default doesn't apply, so the request fails. | `SavingGoalServiceImpl.createSavingGoal` |
| B3 | `createBudget` returns `budgetMapper.toResponse` directly, so `amountSpent`/`remainingAmount` are null on create (the other methods use `buildBudgetResponse`). | `BudgetServiceImpl` |
| B4 | `updateBudget` doesn't check the unique (category, month, year) constraint, so changing to an existing combination gives a DB error (500). | `BudgetServiceImpl` |
| B5 | Prompt lists only CASH, DEBIT_CARD, CREDIT_CARD, BANK_TRANSFER, but the enum has 7 values. Mobile wallet / online payments (common in PK — JazzCash/Easypaisa) can't be expressed. | `AiSystemPrompt` §4 |
| B6 | `CREATE_EXPENSE` *requires* `paymentMethod`, but the prompt forbids inferring it, so nearly every natural "I spent X on Y" needs a second turn. Combined with no confirmation step, this differs from requirement 9.1. | dispatcher + prompt |
| B7 | UPDATE/DELETE via chat need record IDs, but only natural-language replies are stored in history, and the response prompt discourages showing IDs. So the extractor will rarely have an ID, and edits/deletes by chat will mostly end in NEEDS_INPUT. **(Behavioural; unverified with a live model)** | `AiServiceImpl`, prompts |
| B8 | `UNKNOWN` (greetings, off-topic) → dispatcher default → `ERROR` status, so the response LLM is told the operation failed. | `AiActionDispatcher.dispatch` |
| B9 | Frontend register accepts passwords ≥6 chars; backend requires ≥8. The user gets a generic failure. | `RegisterScreen.jsx` vs `RegisterRequest` |
| B10 | Error messages: the client reads `error.message` from the body, but the backend has no error DTO. Spring's default body has an empty or absent message, and unauthenticated error dispatches to `/error` may be turned into 401 by the security chain (e.g. duplicate-email registration) **(unverified)**. | `client.js`, no `@RestControllerAdvice` |
| B11 | Dashboard recent transactions: expense and income IDs can collide (`key={item.id}`), and income rows render "null · date" because `categoryName` is null. The "Total Expenses" bar width uses *budget* % used. | `DashboardScreen.jsx` |
| B12 | `getCategorySpending(userId, categoryId, …)` returns name "Unknown" when the user has no expenses in that category (name looked up via expenses, not the category table). | `FinancialAnalysisServiceImpl` |
| B13 | `AiResponseSystemPrompt` payment-method translation table also covers only 4 of 7 enums. | |
| B14 | JWT expiry (24h): the app stays "logged in" with a dead token and every screen shows "Failed to load…". There's no auto-logout on 401. | `AuthContext`, `client.js` |
| B15 | Groq `base-url` trailing semicolon (see §8). | `application.yaml` |

### Performance / scalability
- The AI sends the **entire** conversation history on every call. A user has exactly one conversation that never resets, so token cost grows without bound until the model context is exceeded.
- `saveMessage` loads all messages to compute the next sequence number (O(n)). Two concurrent requests can collide on the unique constraint.
- Each chat turn makes 2 LLM calls synchronously on the request thread, with no timeout/retry configuration and no streaming.
- Dashboard recent transactions load all of a user's expenses and incomes, then sort in memory. `checkAffordability` sums all-time records in Java. Expenses, budgets and goals screens fetch everything with no server-side pagination.
- `buildBudgetResponse` runs one SUM query per budget (N+1).
- No indexes on `expenses(user_id, expense_date)`, `incomes(user_id, income_date)`, etc.
- Server-local `LocalDate.now()`/`YearMonth.now()` define "today" and "this month". There's no user timezone.

### Dead / unused code
- `AiExpenseData` (unused record), `UserService`/`UserServiceImpl` (no controller), `CustomUserDetailsService` is used only for login.
- Frontend: `deleteExpenseApi`, `deleteSavingGoalApi` unused. `useEffect` imported but unused in `LoginScreen`. `@react-native/new-app-screen` dependency is unused. TypeScript config is present but the app is JS.
- `Project-Context` and `System-prompt-problem` ship inside the jar (in `resources/`) though they're only notes.
- `.github/modernize/java-upgrade` hook scripts at the root and duplicated under `Frontend/smartspend/.github` are tooling leftovers.

### TODOs
No `TODO`/`FIXME` markers anywhere in backend or frontend source.

### Tests
- Backend: only `SmartSpendApplicationTests.contextLoads` (a `@SpringBootTest` that needs a live local Postgres and `GROQ_API_KEY`; the last run on 2026-08-25 passed). No unit tests for services, dispatcher parsing, security, or mappers. No Testcontainers.
- Frontend: only the template `App.test.tsx` render test (will need mocks for AsyncStorage and navigation to pass) **(unverified)**.
- No tests for the AI pipeline (e.g., a fixed set of utterances → expected action/data), even though it's the riskiest part.

---

## Quick reference — endpoints

| Method | Path | Auth | userId source |
|---|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public | — |
| GET | `/api/categories`, `/api/categories/{id}` | JWT | — |
| CRUD | `/api/expenses` (+ `/search`, `/category/{id}`, `/date-range`) | JWT | **query param** ⚠️ |
| CRUD | `/api/incomes` (+ `/search`, `/date-range`) | JWT | **query param** ⚠️ |
| CRUD | `/api/budgets` (+ `/month`, `/category`) | JWT | **query param** ⚠️ |
| CRUD | `/api/saving-goals` | JWT | **query param** ⚠️ |
| GET | `/api/dashboard` | JWT | **query param** ⚠️ |
| GET | `/api/ai/chat?message=` | JWT | JWT subject ✅ |
