# Dependency Injection (Dagger Hilt)

## Overview

**Track Expense** uses **Dagger Hilt** for dependency injection across the application. Hilt
standardizes dependency scoping and lifecycle management, providing singleton instances for network
clients, local persistence, repositories, and managers.

---

## Hilt Modules (`core/di/`, `data/`, etc.)

1. **`NetworkModule.kt`**: Provides Singleton instances of Retrofit, OkHttpClient, Gson, and OkHttp
   Interceptors (`AuthInterceptor`, `HttpLoggingInterceptor`).
2. **`ApiEndPointModule.kt`**: Provides Retrofit API service implementations (`ApiEndPoint`,
   `AuthenticatedApiEndPoint`).
3. **`RepositoryModule.kt`**: Binds repository interfaces (`TransactionRepository`,
   `CategoryRepository`, `BudgetRepository`, etc.) to their concrete implementations (
   `TransactionRepositoryImpl`, etc.).
4. **`CommonModules.kt`**: Provides shared utility singletons, formatters, and secure preference
   providers (`SharedPref`).
5. **`ConnectivityModule.kt`**: Provides network state observers (`NetworkConnectivityObserver`).
