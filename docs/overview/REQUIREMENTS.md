# Requirements Specification

## 1. System Requirements

- **Operating System**: Android 8.0 (API Level 26) or higher.
- **Target SDK**: Android 15 (API Level 35).
- **Compile SDK**: Android 15 / 16 (API Level 37).
- **Architecture**: 64-bit and 32-bit ARM / x86 architectures.
- **Storage**: Minimum ~50MB free storage for app installation and local cache.

---

## 2. Functional Requirements

### 2.1 Authentication & Security

- Users must be able to sign up, log in, and authenticate via email/password or Google Sign-In.
- Access tokens and refresh tokens must be securely stored using `EncryptedSharedPreferences` backed
  by Android KeyStore.
- The app must automatically refresh expired access tokens using the refresh token via OkHttp
  `AuthInterceptor`.
- On unrecoverable authentication errors (HTTP 403), the app must automatically log out the user and
  trigger `SessionExpiredEvent`.
- Users must be able to secure the app using biometric authentication (`androidx.biometric`).

### 2.2 Dashboard

- Display a summary card showing total income, total expenses, and net balance.
- Display recent transactions list with quick navigation.
- Provide quick action buttons for common tasks (add transaction, view budgets, view insights).
- Display hot category breakdown.

### 2.3 Transactions

- Support full CRUD operations (Create, Read, Update, Delete) for income and expense transactions.
- Support high-performance pagination using Jetpack Paging 3 (`TransactionPagingSource`).
- Support multi-criteria filtering by date ranges, amount limits, payment methods, categories, and
  tags.

### 2.4 Categories & Budgets

- Allow creation and listing of custom expense/income categories.
- Provide category detail views with transaction breakdown charts.
- Allow creation and tracking of financial budgets against specific categories.

### 2.5 Payment Methods & Tags

- Manage custom payment methods (credit cards, bank accounts, digital wallets).
- Create, list, and delete custom tags for transaction labeling.

### 2.6 Financial Insights

- Provide period-based financial analytics (daily, weekly, monthly, yearly).
- Render interactive cash flow charts and category distribution graphs using `compose-charts`.

---

## 3. Non-Functional Requirements

- **Performance**: UI rendering must maintain a smooth 60/120 FPS using Jetpack Compose state
  hoisting and lazy lists.
- **Reliability**: Robust error handling via `Resource<T>` wrapper and `ErrorFormatter` ensuring
  graceful failure recovery.
- **Offline Readiness**: Local caching and offline resilience with real-time network connectivity
  observation.
- **Code Quality**: 100% Kotlin codebase adhering to Clean Architecture principles with
  comprehensive unit test coverage.
