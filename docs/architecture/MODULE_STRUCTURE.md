# Module Structure

## Overview

**Track Expense** is organized as a robust single-module Android application (`:app`) with clear
internal package boundaries enforcing Clean Architecture.

---

## Directory Layout (`app/src/main/java/com/paras/trackit/`)

```
com/paras/trackit/
├── ExpenseApplication.kt         # Application entry point (@HiltAndroidApp)
├── core/                         # Infrastructure & cross-cutting concerns
│   ├── base/                     # BaseViewModel
│   ├── di/                       # Hilt modules (Network, Repository, Common)
│   ├── events/                   # App-wide events (SessionExpiredEvent)
│   ├── logging/                  # CrashlyticsTree
│   ├── managers/                 # FormatterManager, BiometricPromptManager, AppLockManager
│   ├── models/                   # Shared UI enums and models
│   ├── network/                  # Retrofit setup, AuthInterceptor, NetworkRepository
│   ├── paging3/                  # TransactionPagingSource, BudgetPagingSource
│   ├── persistence/              # EncryptedSharedPreferences (SharedPrefImpl)
│   ├── ui/                       # Design system theme and generic UI components
│   └── util/                     # Constants, Extensions, UiHelper
├── data/                         # Data layer implementations
│   ├── models/                   # API Response DTOs
│   └── repositories/             # Repository implementations
├── domain/                       # Domain layer (business logic)
│   ├── budget/                   # Budget Use Cases
│   ├── categories/               # Category Use Cases
│   ├── dashboard/                # Dashboard Use Cases
│   ├── insights/                 # Insight Use Cases
│   ├── login/                    # Login Use Cases
│   ├── models/                   # Domain Models
│   ├── paymentMethods/           # Payment Method Use Cases
│   ├── register/                 # Registration Use Cases
│   ├── repositories/             # Repository interfaces
│   ├── splash/                   # Splash/Config Use Cases
│   ├── tags/                     # Tag Use Cases
│   └── transaction/              # Transaction Use Cases
└── presentation/                 # Presentation layer (UI & ViewModels)
    ├── budget/                   # Budget screens & ViewModels
    ├── categories/               # Category screens & ViewModels
    ├── dashboard/                # Dashboard screen & ViewModel
    ├── home/                     # Home screen container
    ├── insight/                  # Insights screen & ViewModel
    ├── login/                    # Login screen & ViewModel
    ├── mainActivity/             # MainActivity & MainViewModel
    ├── navigation/               # ExpenseNavHost and Route definitions
    ├── notification/             # Notification screen
    ├── onboarding/               # Onboarding screen & ViewModel
    ├── paymentMethods/           # Payment methods screens & ViewModels
    ├── profile/                  # Profile screen
    ├── register/                 # Register screen & ViewModel
    ├── setting/                  # Settings screen
    ├── splash/                   # Splash screen & ViewModel
    ├── tag/                      # Tags screen & ViewModel
    └── transactions/             # Transactions CRUD & listing screens
```
