# Guidelines for AI Coding Agents (`AGENTS.md`)

This document provides definitive instructions, architectural principles, and coding standards for
AI coding agents (such as Gemini, Claude Code, GitHub Copilot, Cursor, and OpenAI Codex) working on
the **Track Expense** Android application.

---

## 1. Project Overview

- **App Name**: Track Expense (`TrackIt`)
- **Package Name**: `com.paras.trackit`
- **Architecture**: Clean Architecture with MVVM / MVI pattern and Jetpack Compose.
- **Min SDK**: 26 (Android 8.0) | **Target SDK**: 35 | **Compile SDK**: 37.

---

## 2. Technology Stack & Rules

- **Language**: Kotlin 100% (Strict null-safety, coroutines, flows).
- **UI Framework**: Jetpack Compose and Material 3 (`androidx.compose.material3`). **Do not**
  introduce XML layouts or fragments.
- **Dependency Injection**: Dagger Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@Inject`).
- **Networking**: Retrofit 2 + OkHttp 3 with Gson. Use `SafeApiCall` / `Resource<T>` wrappers.
- **Local Storage**: `EncryptedSharedPreferences` (`androidx.security.crypto`) for secure preference
  storage.

---

## 3. Package Structure & Naming Conventions

Maintain strict separation of concerns across packages under `com.paras.trackit`:

- `core/`: Shared infrastructure, base classes (`BaseViewModel`), managers (`FormatterManager`,
  `ValidatorManager`), network interceptors (`AuthInterceptor`), security, and generic UI
  components (`ExpenseButton`, `ExpenseTextField`).
- `data/`: Repository implementations (`TransactionRepositoryImpl`, etc.) and API response DTO
  models (`*.kt`).
- `domain/`: Pure Kotlin business logic. Contains Use Cases (`CreateTransactionUseCase`, etc.),
  domain models, and repository interfaces.
- `presentation/`: UI feature modules structured by feature (e.g., `transactions/addUpdate/`,
  `dashboard/`, `budget/listing/`). Each feature contains its ViewModel, Screen composable, and MVI
  Contract interface (`UiState`, `UiEvent`, `SideEffect`).

---

## 4. Kotlin Coding Standards

- **Immutability**: Prefer `val` over `var`. Use `data class` for models and UI states.
- **Coroutines**: Always use structured concurrency. Inject `Dispatchers.IO` or
  `CoroutineDispatcher` via Hilt; do not hardcode dispatchers in ViewModels.
- **Null Safety**: Avoid `!!`. Use safe calls (`?.`), Elvis operator (`?:`), and idiomatic Kotlin
  scope functions (`let`, `apply`, `run`).

---

## 5. Jetpack Compose Guidelines

- **State Hoisting**: Separate stateful and stateless composables. Pass callbacks for user
  interactions.
- **MVI Contract Pattern**: Every feature presentation module must define an MVI contract:
  ```kotlin
  data class FeatureUiState(val isLoading: Boolean = false, val data: List<Item> = emptyList())
  sealed interface FeatureUiEvent { data class OnItemClicked(val id: String) : FeatureUiEvent }
  sealed interface FeatureSideEffect { data class ShowToast(val message: String) : FeatureSideEffect }
  ```
- **Modifiers**: Always accept an optional `modifier: Modifier = Modifier` as the first parameter in
  custom composables and pass it down to the root layout element.

---

## 6. ViewModel & State Management Rules

- **BaseViewModel**: All ViewModels must extend `BaseViewModel` to standardize state emission and
  side effects.
- **StateFlow**: Expose UI state as `StateFlow<UiState>` using `stateIn` with
  `SharingStarted.WhileSubscribed(5000)`.
- **SideEffects**: Emit one-off events (navigation, toasts, dialogs) via `SharedFlow` or `Channel`.

---

## 7. Repository & UseCase Responsibilities

- **Use Cases**: Encapsulate a single business operation (e.g., `LoginUseCase`,
  `CreateTransactionUseCase`). They must be pure Kotlin classes invoked from ViewModels.
- **Repositories**: Depend on Retrofit API interfaces. Repositories map DTOs to clean Domain models
  and handle error wrapping into `Resource<T>`.

---

## 8. Database & Security Rules

- **EncryptedSharedPreferences**: Use `SharedPrefImpl` for sensitive local keys and tokens. Never
  store plaintext auth tokens or credentials in standard `SharedPreferences` or unencrypted files.
- **Network Interceptor**: `AuthInterceptor` automatically injects Bearer tokens, handles token
  refresh on HTTP 401, and dispatches `SessionExpiredEvent` on HTTP 403.

---

## 9. Testing Requirements

- **Unit Tests**: Every new UseCase and ViewModel must include comprehensive unit tests using JUnit,
  Coroutines Test, Turbine, and MockK.
- **Dispatchers**: Use `MainDispatcherRule` to test coroutines in ViewModels.

---

## 10. Security & Compliance

- **No Secrets in Code**: Never hardcode API keys, passwords, or signing keys. Always retrieve
  secrets via `local.properties` and Gradle `buildConfigField`.
- **Strict Prohibition on Unapproved Shell Edits**: When editing files, use specialized tools (
  `write_file`, `replace_file_content`, `multi_replace_file_content`). Never use `sed -i` or
  destructive shell commands.
