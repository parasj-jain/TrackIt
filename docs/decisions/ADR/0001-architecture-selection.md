# ADR-0001: Clean Architecture and MVVM/MVI Selection

## Status

Accepted

## Context

Track Expense requires a scalable, maintainable, and highly testable architecture capable of
handling complex financial data, multiple API integrations, and a declarative UI.

## Decision

We adopted **Clean Architecture** combined with the **MVVM / MVI** design pattern and **Jetpack
Compose**. The codebase is partitioned into four distinct layers: Presentation, Domain, Data, and
Core.

## Alternatives Considered

- **Traditional MVC / MVP**: Rejected due to tight coupling and poor testability.
- **Single-layer architecture**: Rejected because business logic mixed with UI code leads to
  maintenance bottlenecks.

## Consequences

- **Benefits**: Excellent testability of Use Cases and ViewModels, clear separation of concerns, and
  framework independence for business rules.
- **Trade-offs**: Increased boilerplate with multiple layers and domain/data mapping classes.
