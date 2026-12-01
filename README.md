<!--
  TrackIt — product landing page README
  Keep product claims aligned with features that are implemented in the app.
-->

<div align="center">

<img src="app/src/main/res/drawable/trackit_logo.png" alt="TrackIt app logo" width="112" />

# TrackIt

### Track your expenses. Save more. Achieve your goals.

A personal finance companion for recording income and expenses, organizing transactions, setting budgets, and understanding where your money goes.

[Explore the app](#-the-app) · [Features](#-manage-your-money-with-clarity) · [Technology](#-built-for-android) · [Documentation](#-project-documentation)

<br />

[![Android CI](https://github.com/parasj-jain/Expense-Android/actions/workflows/android.yml/badge.svg)](https://github.com/parasj-jain/Expense-Android/actions/workflows/android.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26-brightgreen)](https://developer.android.com/about/versions/oreo)

</div>

---

## Your money, in one clear view

TrackIt is an Android personal finance and expense tracking app designed to make everyday money management easier. Record transactions, keep spending organized, create budgets, and review financial activity through a focused dashboard and insights.

Whether you are tracking a quick purchase or reviewing a month of expenses, TrackIt brings the essentials together in one place.

## ✨ Manage your money with clarity

<table>
  <tr>
    <td width="50%">
      <h3>📊 See your financial overview</h3>
      Review your income, expenses, cash flow, categories, and budget progress from the dashboard.
    </td>
    <td width="50%">
      <h3>💳 Keep every transaction organized</h3>
      Record income and expenses with a category, date, payment method, tags, merchant, and optional notes.
    </td>
  </tr>
  <tr>
    <td width="50%">
      <h3>🔎 Find transactions faster</h3>
      Search and filter transactions by date range, amount range, type, category, and payment method.
    </td>
    <td width="50%">
      <h3>🎯 Set and follow budgets</h3>
      Create budgets for a time period and monitor spending against the amount you planned.
    </td>
  </tr>
  <tr>
    <td width="50%">
      <h3>📈 Understand spending patterns</h3>
      Review period-based financial summaries, cash-flow charts, and category breakdowns.
    </td>
    <td width="50%">
      <h3>⚙️ Make the app yours</h3>
      Manage categories, payment methods, tags, currency preferences, date format, and appearance settings.
    </td>
  </tr>
</table>

## 📱 The app

Explore the TrackIt experience through the screens below.

<table>
  <tr>
    <td align="center" width="33%">
      <strong>Dashboard</strong><br />
      <img src="docs/screenshots/01-dashboard.jpg" width="230" alt="TrackIt dashboard showing financial summary, cash flow, categories and budgets" />
    </td>
    <td align="center" width="33%">
      <strong>Transactions</strong><br />
      <img src="docs/screenshots/02-transactions.jpg" width="230" alt="TrackIt transaction list" />
    </td>
    <td align="center" width="33%">
      <strong>Transaction filters</strong><br />
      <img src="docs/screenshots/03-transaction-filters.jpg" width="230" alt="TrackIt transaction filters for date, amount, type, category and payment method" />
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <strong>Add transaction</strong><br />
      <img src="docs/screenshots/04-add-transaction.jpg" width="230" alt="TrackIt add transaction form" />
    </td>
    <td align="center" width="33%">
      <strong>Insights</strong><br />
      <img src="docs/screenshots/05-insights.jpg" width="230" alt="TrackIt financial insights and category breakdown" />
    </td>
    <td align="center" width="33%">
      <strong>Account & settings</strong><br />
      <img src="docs/screenshots/06-account.jpg" width="230" alt="TrackIt account and app settings screen with sample profile details" />
    </td>
  </tr>
</table>

## 🔐 Account and app security

TrackIt includes account sign-in and registration, Google Sign-In, and an optional app lock using device authentication. The app uses Android security features for protected local preferences and includes session handling for authenticated API requests.

Security depends on correct configuration of the app, backend, Firebase project, and deployment environment. Do not treat the presence of these features as a guarantee that every deployment is secure.

## 🧭 What is available

- [x] Dashboard and financial summary
- [x] Income and expense transactions
- [x] Transaction search and multi-criteria filters
- [x] Custom categories
- [x] Payment method management
- [x] Tags
- [x] Budgets and budget progress
- [x] Period-based financial insights and charts
- [x] Account preferences and appearance settings
- [x] Login, registration, Google Sign-In, and app lock
- [ ] OCR receipt scanning
- [ ] SMS expense detection and automatic import
- [ ] Recurring transactions and bill reminders
- [ ] AI financial assistant

Planned items are not currently represented as available app features.

## 🛠️ Built for Android

TrackIt is developed using modern Android technologies and a layered architecture.

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM / MVI |
| Dependency injection | Dagger Hilt |
| Networking | Retrofit, OkHttp, Gson |
| Asynchronous work | Kotlin Coroutines, StateFlow, SharedFlow |
| Pagination | Android Paging 3 |
| Image loading | Coil |
| Security | AndroidX Security, Android KeyStore, Biometric APIs |
| Analytics and diagnostics | Firebase Analytics, Firebase Crashlytics |
| Testing | JUnit, Coroutines Test, Turbine, MockK |

## 📚 Project documentation

Technical documentation for the Android project is available in the [docs](docs/) directory.

- [Product overview](docs/overview/PRODUCT_OVERVIEW.md)
- [Architecture](docs/architecture/ARCHITECTURE.md)
- [Transactions](docs/features/TRANSACTIONS.md)
- [Development setup](docs/development/SETUP.md)
- [Design system](docs/design/DESIGN_SYSTEM.md)
- [Backend and authentication](docs/backend/AUTHENTICATION.md)
- [Architecture decision records](docs/decisions/ADR/0001-architecture-selection.md)

## 🚀 Build the project

### Requirements

- Android Studio (Ladybug / Koala or newer)
- JDK 17 recommended
- Android SDK with API level 37 installed
- Android device or emulator running Android 8.0 (API 26) or later

### Get the source

```bash
git clone https://github.com/parasj-jain/Expense-Android.git
cd Expense-Android
```

### Configure local properties

Create a `local.properties` file in the project root. Keep environment-specific values and credentials out of version control.

Example configuration:

```properties
BASE_URL="https://your-api-base-url.com/"
WEBSITE_URL="https://your-website.com/"
TERM_CONDITION_URL="https://your-website.com/terms"
POLICIES_URL="https://your-website.com/privacy"
SHARED_PREF_NAME="track_expense_secure_prefs"
GOOGLE_SIGN_IN_CLIENT_ID="your_google_client_id.apps.googleusercontent.com"
```

Configure Firebase for your own project as required by the app. Do not commit private keys, service-account credentials, signing credentials, or production secrets.

### Build and run

Build a debug APK:

```bash
./gradlew :app:assembleDebug
```

Install on a connected device or emulator:

```bash
./gradlew :app:installDebug
```

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

## 🗂️ Architecture at a glance

The codebase separates presentation, business rules, data access, and shared infrastructure.

```mermaid
graph TD
    UI[Presentation - Compose and ViewModels] --> Domain[Domain - Use Cases and Models]
    Domain --> Data[Data - Repositories and DTOs]
    Data --> Network[Core - Networking]
    Data --> Storage[Core - Persistence]
```

- **Presentation** — Compose screens, ViewModels, UI state, and navigation.
- **Domain** — Use cases, domain models, and repository contracts.
- **Data** — Repository implementations, API models, and mappers.
- **Core** — Networking, persistence, security, connectivity, and shared UI infrastructure.

## 🤝 Feedback and support

TrackIt is a proprietary project. Bug reports and feature suggestions can be raised through [GitHub Issues](https://github.com/parasj-jain/Expense-Android/issues). Please do not include passwords, access tokens, personal financial details, or other sensitive information in public issues.

For security concerns, follow the process described in [SECURITY.md](SECURITY.md).

Code contributions are not open to unsolicited submissions. Read [CONTRIBUTING.md](CONTRIBUTING.md) before proposing code changes.

## 📄 Proprietary notice

Copyright © 2026 Paras Jain. All rights reserved.

The original source code, documentation, and project materials in this repository are proprietary. Except for the limited rights expressly granted by GitHub's Terms of Service and applicable law, no license or other permission is granted to use, copy, modify, adapt, distribute, sublicense, or commercially exploit these materials without prior written permission from the copyright holder.

Third-party libraries, dependencies, fonts, icons, and other assets are not covered by this notice and remain subject to their respective licenses and terms.

---

<div align="center">

**TrackIt**  
Track expenses. Save more. Achieve your goals.

</div>
