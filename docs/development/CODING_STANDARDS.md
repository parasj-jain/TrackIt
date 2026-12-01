# Coding Standards

## Kotlin Style Guidelines

- Follow official Kotlin coding conventions.
- Prefer `val` over `var` for immutability.
- Use data classes for data models and UI states.
- Avoid null-assertion (`!!`). Use safe calls (`?.`) and Elvis operator (`?:`).

---

## Clean Architecture Rules

- **Dependency Rule**: Dependencies must point inwards. Presentation depends on Domain; Data depends
  on Domain. Domain depends on nothing.
- **Use Cases**: Each UseCase must represent a single business operation and be a pure Kotlin class.
- **Repositories**: Repository implementations reside in `data/` and implement interfaces defined in
  `domain/`.

---

## Jetpack Compose Guidelines

- **State Hoisting**: Separate stateful and stateless composables.
- **Modifiers**: Always accept an optional `modifier: Modifier = Modifier` as the first parameter in
  custom composables.
- **MVI Contract**: Standardize feature architecture with `UiState`, `UiEvent`, and `SideEffect`.
