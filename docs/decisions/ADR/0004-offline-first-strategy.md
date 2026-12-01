# ADR-0004: Offline-First Strategy and Network Resilience

## Status

Accepted

## Context

Users expect financial applications to remain functional and responsive even when network
connectivity is intermittent or unavailable.

## Decision

We implemented a robust offline-first strategy featuring real-time network connectivity
observation (`NetworkConnectivityObserver`), a reactive banner (`NetworkConnectivityBanner`), and
safe API wrappers (`Resource<T>`).

## Alternatives Considered

- **Online-only requirement**: Rejected because network drops would crash or freeze the app during
  data retrieval.

## Consequences

- **Benefits**: Graceful degradation when offline, clear user feedback via connectivity banners, and
  resilient error formatting.
- **Trade-offs**: Additional complexity in managing cached states and error recovery flows.
