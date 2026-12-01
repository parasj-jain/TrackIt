# Track Expense - Architecture & Implementation Summary

## 📌 Overview

Track Expense is an Android application for managing personal finances, tracking income/expenses,
viewing financial insights, budgeting, and organizing transactions by categories and tags.

The application follows **Clean Architecture** principles and **MVVM / MVI pattern** with **Jetpack
Compose** for the UI layer, **Hilt** for dependency injection, **Retrofit & OkHttp** for networking,
**Room Database** for local storage, and **EncryptedSharedPreferences** for secure storage.

---

## 🏗️ Architecture & Component Overview

### 1. Multi-Module Setup

- **`:app` Module**: Houses the UI, ViewModels, Use Cases, Repositories, Network infrastructure,
  Navigation, and App Configuration.
- **`:persistence` Module**: Android Library module encapsulating the Room database (
  `ExpensesDatabase`), entities (`TransactionEntity`, `CategoryEntity`, `BudgetEntity`, `TagEntity`,
  `UserEntity`), DAOs, and Hilt database provider bindings.

### 2. Presentation Layer (`presentation/`)

- Built entirely with **Jetpack Compose** and **Material 3**.
- Features are structured with **MVI Contract interfaces** defining `UiState`, `UiEvent`, and
  `SideEffect` / `UiEffect`.
- ViewModels inherit from `BaseViewModel` to maintain reactive state flows using Kotlin `StateFlow`
  and `SharedFlow`.
- **Navigation**: `ExpenseNavHost` manages navigation graphs across Splash, Onboarding,
  Authentication, Home, Dashboard, Transactions, Categories, Budgets, Payment Methods, Insights,
  Tags, Profile, and Settings.

### 3. Domain Layer (`domain/`)

- Contains pure Kotlin Use Cases organized by feature domain (e.g., `CreateTransactionUseCase`,
  `FetchDashboardPageUseCase`, `FetchInsightUseCase`, `LoginUseCase`, etc.).
- Defines domain models and repository interface abstractions.

### 4. Data Layer (`data/`)

- Implements repository interfaces (`TransactionRepositoryImpl`, `CategoryRepositoryImpl`,
  `BudgetRepositoryImpl`, etc.).
- Converts API DTOs and Room entities into clean Domain models.

### 5. Core Infrastructure (`core/`)

- **Network & Authentication**:
  - `AuthInterceptor`: Manages Bearer authorization headers, catches 401 Unauthorized responses to
    perform synchronous token refreshes via `ApiEndPoint.refreshToken()`, and catches 403 Forbidden
    responses to automatically log out users and emit `SessionExpiredEvent`.
  - `ApiEndPoint` & `AuthenticatedApiEndPoint`: Separate Retrofit interfaces for unauthenticated (
    login, register, token refresh) and authenticated endpoints.
  - `NetworkRepository` (`safeApiCall`): Wraps Retrofit calls into a unified `Resource<T>` state.
- **Secure Persistence (`core/persistence/`)**:
  - `SharedPrefImpl`: Thread-safe singleton implementing `EncryptedSharedPreferences` backed by
    Android KeyStore (`MasterKey` with AES256_GCM) with key/value encryption schemes, automatic data
    migration from legacy preferences, and corruption recovery.
- **Connectivity & Events**:
  - `NetworkConnectivityObserver`: Real-time network state monitoring with
    `NetworkConnectivityBanner`.
  - `SessionExpiredEvent`: App-wide event stream triggering navigation to the login screen upon
    session expiry or unrecoverable 401/403 responses.

---

## 🔐 Authentication & Token Refresh Flow

```
+------------------+         +--------------------+         +-----------------------+
|  Outgoing Request| ------->|   AuthInterceptor  | ------->| Injects Authorization |
+------------------+         +--------------------+         |  Bearer <accessToken> |
                                       |                    +-----------------------+
                                       v
                             +--------------------+
                             | Response Received  |
                             +--------------------+
                                /              \
                      HTTP 401 /                \ HTTP 403
                              v                  v
                   +-------------------+   +--------------------+
                   | Synchronous Lock  |   | Clear Tokens       |
                   | Refresh Request   |   | Logout User        |
                   +-------------------+   | SessionExpiredEvent|
                      /             \      +--------------------+
              Success/               \ Failed
                    v                 v
           +-----------------+   +--------------------+
           | Save New Tokens |   | Clear Tokens       |
           | Retry Request   |   | Logout User        |
           +-----------------+   | SessionExpiredEvent|
                                 +--------------------+
```

---

## 🧪 Testing Coverage

The codebase includes an extensive unit test suite in `app/src/test`:

- **Network Tests**: `AuthInterceptorTest` (verifying token injection, 401 refresh, retry logic, and
  403 logout), `SafeApiCallTest`, and `AppErrorTest`.
- **Domain Tests**: Unit tests covering all UseCases across budgets, categories, dashboard,
  insights, login, payment methods, registration, splash, tags, and transactions.
- **ViewModel Tests**: Comprehensive unit tests covering all feature ViewModels verifying state
  updates and side effects using `MainDispatcherRule`, `Turbine`, and `MockK`.

---

## 📋 Features Summary

| Feature Area            | Key Functionality                                                                                                                            |
|-------------------------|----------------------------------------------------------------------------------------------------------------------------------------------|
| **Authentication**      | Login, Registration, Token Storage in EncryptedSharedPreferences, Automatic Token Refresh, Session Expiration Handling                       |
| **Dashboard**           | Financial summary, recent transactions, quick actions, hot category breakdown                                                                |
| **Transactions**        | Full CRUD, pagination via Paging 3 (`TransactionPagingSource`), multi-criteria filtering (date, amount range, payment method, category, tag) |
| **Categories**          | Category creation, listing, detail view with transaction charts                                                                              |
| **Budgets**             | Budget creation, listing, tracking category allocations                                                                                      |
| **Payment Methods**     | Custom payment method management (Add/Update/Delete)                                                                                         |
| **Insights**            | Period-based financial analytics with custom Compose charts                                                                                  |
| **Tags**                | Tag creation, deletion, list management                                                                                                      |
| **Offline Persistence** | Room Database support in `:persistence` module for offline access                                                                            |

---

**Last Updated**: Current Version
**Build Status**: ✅ Compiles & All Unit Tests Operational
