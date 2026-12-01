# Glossary

- **Clean Architecture**: An architectural pattern emphasizing separation of concerns by dividing
  software into distinct layers (Presentation, Domain, Data, Core) with unidirectional dependency
  rules.
- **MVI (Model-View-Intent)**: A reactive architectural pattern where UI state (`UiState`) is
  immutable, user actions are expressed as intents/events (`UiEvent`), and one-off events are
  emitted as side effects.
- **Jetpack Compose**: Android's modern native UI toolkit for building declarative user interfaces.
- **Dagger Hilt**: A dependency injection library built on top of Dagger, specifically designed for
  Android apps to simplify dependency wiring.
- **StateFlow**: A Kotlin Flow that emits current and new state updates to subscribers, commonly
  used in ViewModels for UI state management.
- **SharedFlow**: A hot Kotlin Flow designed for emitting one-off events (side effects) such as
  navigation triggers, toasts, or error dialogs.
- **Use Case**: A pure Kotlin class encapsulating a single specific business rule or operation in
  the domain layer.
- **Repository**: An architectural component in the data layer that abstracts data sources (API and
  local persistence) and provides clean domain models to use cases.
- **EncryptedSharedPreferences**: A Jetpack Security library class that encrypts keys and values
  using Android KeyStore (AES256_GCM).
- **Paging 3**: Jetpack library for loading and displaying pages of data from a remote source or
  local database efficiently.
- **AuthInterceptor**: A custom OkHttp Interceptor responsible for injecting Bearer tokens into
  outgoing requests and handling 401/403 HTTP authorization responses.
- **Resource**: A sealed class wrapper (`Success`, `Error`, `Loading`) representing the state of
  asynchronous data operations.
