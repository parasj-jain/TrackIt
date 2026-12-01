# Architecture Documentation

## Overview

**Track Expense** is built upon strict **Clean Architecture** principles and the **MVVM / MVI (
Model-View-Intent)** design pattern using **Jetpack Compose** for the presentation tier. This
architecture ensures high testability, maintainability, separation of concerns, and independence
from external frameworks.

---

## Clean Architecture Layers

```mermaid
graph TD
    subgraph Presentation ["Presentation Layer (UI & ViewModels)"]
        UI[Jetpack Compose Screens]
        VM[BaseViewModel & MVI Contracts]
    end

    subgraph Domain ["Domain Layer (Business Logic)"]
        UC[Use Cases]
        DM[Domain Models]
        RI[Repository Interfaces]
    end

    subgraph Data ["Data Layer (Data Sources)"]
        IMPL[Repository Implementations]
        DTO[API DTOs & Mappers]
    end

    subgraph Core ["Core Infrastructure"]
        NET[Retrofit & AuthInterceptor]
        SEC[EncryptedSharedPreferences]
    end

    UI -->|Dispatches Events| VM
    VM -->|Invokes| UC
    UC -->|Uses| RI
    UC -->|Returns| DM
    IMPL -.->|Implements| RI
    IMPL -->|Fetches via| NET
    IMPL -->|Persists via| SEC
```

### 1. Presentation Layer (`presentation/`)

- Built with **Jetpack Compose** and **Material 3**.
- Features follow the **MVI Contract Pattern** (`UiState`, `UiEvent`, `SideEffect`).
- ViewModels inherit from `BaseViewModel` and expose immutable `StateFlow<UiState>` to UI
  composables.

### 2. Domain Layer (`domain/`)

- Contains pure Kotlin business logic free of Android framework dependencies.
- **Use Cases**: Encapsulate single domain operations (e.g., `CreateTransactionUseCase`,
  `LoginUseCase`).
- **Repository Interfaces**: Abstract data contracts implemented by the data layer.

### 3. Data Layer (`data/`)

- Implements repository interfaces (`TransactionRepositoryImpl`, `CategoryRepositoryImpl`, etc.).
- Converts network DTOs and local cache models into clean domain models.

### 4. Core Infrastructure (`core/`)

- Houses cross-cutting concerns: Retrofit network modules, OkHttp `AuthInterceptor`, secure
  persistence (`EncryptedSharedPreferences`), network connectivity observers, formatters, and
  reusable UI components.
