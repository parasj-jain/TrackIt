# ADR-0003: State Management with StateFlow and SharedFlow

## Status

Accepted

## Context

Reactive UI rendering in Jetpack Compose requires a robust, lifecycle-aware state management
solution that handles continuous state streams and transient side effects.

## Decision

We adopted Kotlin **`StateFlow`** for immutable UI state emission and **`SharedFlow`** / channels
for one-off side effects (navigation, toasts), adhering to the MVI contract pattern.

## Alternatives Considered

- **LiveData**: Rejected in favor of Kotlin Coroutines Flow for better multiplatform compatibility
  and powerful operators.
- **Compose MutableState only**: Rejected because business logic and state persistence require
  structured ViewModel state management.

## Consequences

- **Benefits**: Lifecycle-aware state emission (`WhileSubscribed`), clean separation of state and
  side effects, and seamless integration with Jetpack Compose.
- **Trade-offs**: Requires understanding of Flow operators and cold vs. hot stream behaviors.
