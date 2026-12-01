# Data Flow & State Management

## Overview

**Track Expense** enforces a strict **Unidirectional Data Flow (UDF)** model across all
architectural layers. State flows downwards from ViewModels to UI Composables, while user actions
and events flow upwards as intents.

---

## Unidirectional Data Flow Diagram

```mermaid
graph LR
    User[User Interaction] -->|UI Event| Composable[Jetpack Compose UI]
    Composable -->|Action / Intent| VM[ViewModel]
    VM -->|Invokes| UC[Use Case]
    UC -->|Requests Data| Repo[Repository]
    Repo -->|API / Local Storage| DataSource[Retrofit / EncryptedPrefs]
    DataSource -->|Resource Wrapper| Repo
    Repo -->|Domain Model| UC
    UC -->|Result State| VM
    VM -->|Emits StateFlow| Composable
```

---

## State Management Patterns

1. **Immutable UI State (`UiState`)**: ViewModels expose UI state as `StateFlow<UiState>` created
   via `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialState)`.
2. **One-Off Side Effects (`SideEffect` / `UiEffect`)**: Transient events like navigation triggers,
   toast messages, and error snackbars are emitted via `SharedFlow` or channels.
3. **`Resource<T>` Wrapper**: Asynchronous network and database operations are encapsulated in a
   `Resource<T>` sealed class (`Success`, `Error`, `Loading`), ensuring robust error handling and
   loading state propagation across layers.
