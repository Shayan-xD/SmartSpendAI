<div align="center">

<img src="Design/logo/smartspend-mark.svg" alt="SmartSpend AI logo" width="112">

# SmartSpend AI

**A personal finance app you can talk to, in English or Roman Urdu.**

![Java](https://img.shields.io/badge/Java-21-E76F00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI-2.0.0-6DB33F?style=flat-square&logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Flyway-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![React Native](https://img.shields.io/badge/React_Native-0.87.0-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Platform](https://img.shields.io/badge/Platform-Android-34A853?style=flat-square&logo=android&logoColor=white)

[Features](#features) •
[How the AI chat works](#how-the-ai-chat-works) •
[Tech stack](#tech-stack) •
[Getting started](#getting-started) •
[Deployment](#deployment) •
[Roadmap](#roadmap)

</div>

## Overview

Most expense trackers fail for the same reason: filling in a form for every purchase gets old fast.
SmartSpend AI lets you type *"Spent 1,200 on lunch, paid cash"* instead, and turns the sentence into a real record.
The app then shows where your money went, how your budgets are holding up and what you are saving for.
Amounts are shown in Pakistani rupees (Rs.) unless you pick another currency.

## Features

|  | Feature | What you can do |
| --- | --- | --- |
| 🧾 | **Expenses** | Browse spending grouped by day, and filter it by category and period |
| 📊 | **Budgets** | Set monthly limits per category and see which are on track, close or over |
| 🎯 | **Savings goals** | Save towards a target amount, with an optional deadline |
| 💰 | **Income** | Record what you earn through the chat, and see it in your monthly balance |
| 🏠 | **Dashboard** | See your balance, savings rate, changes since last month, budget use and goals, with charts for categories, the last six months and this month's spending |
| 👤 | **Profile** | Change your name, password and currency symbol |
| 💬 | **AI chat** | Add, update, delete and ask about all of the above in plain language |

Records are added and edited through the chat. The other screens are for reading and filtering.

**Things you can type**

| English | Roman Urdu |
| --- | --- |
| Spent 1,200 on lunch, paid cash | Kal 500 ka petrol dalwaya, cash diya |
| Set a food budget of 15,000 for this month | Is mahine khane par kitna kharch hua? |
| How much can I safely spend? | Is mahine ke sab se bare kharche dikhao |

## How the AI chat works

The language model never touches the database. It only turns a message into a structured action. The backend decides what happens, and its result is what the reply is based on.

```mermaid
flowchart TD
    A["User message"] --> B["Load recent conversation history"]
    B --> C["LLM extracts a JSON action<br/>action + data + language"]
    C --> D{"Greeting, thanks<br/>or off topic?"}
    D -- Yes --> E["Fixed reply"]
    D -- No --> F["AI Action Dispatcher"]
    F --> G["Domain service<br/>expense, income, budget, goal, analysis"]
    G <--> H[("PostgreSQL")]
    G --> I{"Simple create,<br/>update or delete?"}
    I -- Yes --> J["Confirmation written in code"]
    I -- "No, or details missing" --> K["LLM writes the reply<br/>from the backend result"]
    E --> L["Save both messages"]
    J --> L
    K --> L
    L --> M["Response in the user's language"]
```

For example, *"Spent 1,200 on lunch, paid cash"* becomes something like:

```json
{
  "action": "CREATE_EXPENSE",
  "data": {
    "title": "Lunch",
    "amount": 1200,
    "category": "Food",
    "paymentMethod": "CASH",
    "date": "2026-12-29"
  },
  "language": "en"
}
```

If a required detail is missing, such as the payment method, the assistant asks for it instead of guessing.

## Tech stack

**Backend**

| Technology | Version | Used for |
| --- | --- | --- |
| Java | 21 | Language |
| Spring Boot | 4.1.0 | REST API, validation, security |
| Spring AI | 2.0.0 | LLM client, pointed at Groq (`openai/gpt-oss-120b`) |
| Spring Data JPA / Hibernate | Managed by Spring Boot | Persistence |
| Flyway | Managed by Spring Boot | Database migrations and seed data |
| PostgreSQL | | Database |
| Spring Security + JWT | Managed by Spring Boot | RSA-signed tokens, BCrypt passwords |
| MapStruct | 1.6.3 | Entity and DTO mapping |

**Mobile app**

| Technology | Version | Used for |
| --- | --- | --- |
| React Native | 0.87.0 | Mobile app |
| React | 19.2.3 | UI |
| React Navigation | 7 | Tabs and screens |
| AsyncStorage | 3.1.1 | Keeping the user signed in |
| react-native-svg | 15.15 | Icons, logo and charts |

## Project structure

```text
SmartSpendAI/
├── Backend/smart-spend/
│   └── src/main/
│       ├── java/com/shayan/smart_spend/
│       │   ├── ai/            Chat pipeline: prompts, dispatcher, conversation
│       │   ├── controller/    REST endpoints
│       │   ├── service/       Business logic and financial analysis
│       │   ├── repository/    Spring Data JPA
│       │   ├── entity/        Database entities
│       │   ├── demo/          Demo data, development only
│       │   └── security/      JWT and Spring Security
│       └── resources/
│           ├── db/            Flyway migrations, dev seed data and prod categories
│           └── keys/          RSA key pair for signing tokens
├── Frontend/smartspend/
│   ├── android/  ios/         Native projects
│   └── src/
│       ├── api/               Backend calls
│       ├── components/        Shared UI
│       ├── navigation/        Tabs and stacks
│       ├── screens/           One file per screen
│       └── theme/             Design tokens
└── Design/                    Logo and original mockups
```

## Getting started

### Prerequisites

- JDK 21
- PostgreSQL
- Node.js 22.11 or newer
- Android SDK with `adb`, and an Android phone with USB debugging turned on
- OpenSSL, to create the signing keys
- A [Groq](https://console.groq.com) API key

### 1. Create the database

```sql
CREATE DATABASE "smart-spend";
```

The backend connects to `localhost:5432` as the user `postgres`. Flyway creates the tables on the first start and adds the categories.

With no profile set, the backend runs with the `dev` profile. It then also fills two demo accounts, `shayan@example.com` and `ali@example.com`, with six months of data ending today. Restarting never adds the same records twice, and a start on a later day adds only the days since. None of this exists in the `prod` profile.

### 2. Create your secrets

None of these are in the repository, so you need your own. Run the commands from `Backend/smart-spend`.

| Secret | Where it goes |
| --- | --- |
| `DB_PASSWORD` | `src/main/resources/application-secrets.yaml` (ignored by Git) |
| `GROQ_API_KEY` | Environment variable |
| RSA key pair | `src/main/resources/keys/` (`private_key.pem` is ignored by Git) |

**Database password:** create `src/main/resources/application-secrets.yaml` containing:

```yaml
DB_PASSWORD: your-postgres-password
```

**Signing keys:** create a private key and its matching public key. This replaces the `public_key.pem` in the repository, which only matches the author's private key.

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out src/main/resources/keys/private_key.pem
openssl pkey -in src/main/resources/keys/private_key.pem -pubout -out src/main/resources/keys/public_key.pem
```

### 3. Start the backend

From `Backend/smart-spend`, on Windows (PowerShell):

```powershell
$env:GROQ_API_KEY = "your-groq-api-key"
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
export GROQ_API_KEY="your-groq-api-key"
sh mvnw spring-boot:run
```

The API runs on `http://localhost:8080`.

### 4. Run the app on an Android phone

Connect the phone by USB, then forward both ports so it can reach your computer:

```bash
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
```

Port 8080 is the backend and 8081 is Metro. Run both commands again whenever the phone reconnects.

**Without a cable:** put the phone and computer on the same Wi-Fi, and run the first command once while the phone is still connected by USB.

```bash
adb tcpip 5555
adb connect <phone-ip>:5555
adb -s <phone-ip>:5555 reverse tcp:8080 tcp:8080
adb -s <phone-ip>:5555 reverse tcp:8081 tcp:8081
```

You can unplug the cable after `adb tcpip`. The phone's IP address is in its Wi-Fi settings.

From `Frontend/smartspend`, install the packages and start Metro:

```bash
npm install
npm start
```

In a second terminal, in the same folder, build and open the app:

```bash
npm run android
```

## Deployment

[DEPLOYMENT.md](DEPLOYMENT.md) covers hosting the backend, every environment variable and building a signed release APK.

## Screenshots

Coming soon. Images will be added to [`docs/screenshots/`](docs/screenshots) under these names:

| Screen | File |
| --- | --- |
| Dashboard | `docs/screenshots/dashboard.png` |
| Expenses | `docs/screenshots/expenses.png` |
| Budgets | `docs/screenshots/budgets.png` |
| Savings goals | `docs/screenshots/goals.png` |
| AI chat | `docs/screenshots/chat.png` |

## Roadmap

- [ ] **AI chat memory:** go beyond the 20 most recent messages used today, and show past conversations in the app
- [ ] **Spending analysis:** bring the alerts and month-end projections now available through the chat into their own screens

## Author

**Muhammad Shayan Chughtai**

[GitHub](https://github.com/Shayan-xD) • [LinkedIn](https://www.linkedin.com/in/shayanchughtai)
