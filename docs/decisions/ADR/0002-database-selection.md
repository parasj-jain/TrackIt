# ADR-0002: EncryptedSharedPreferences Security Strategy

## Status

Accepted

## Context

Financial applications handle sensitive user tokens, credentials, and preference data that must be
protected against extraction on compromised or rooted devices.

## Decision

We adopted **`EncryptedSharedPreferences`** (`androidx.security.crypto`) backed by Android
KeyStore (`MasterKey` with `AES256_GCM_SPEC`) for local credential and preference storage.

## Alternatives Considered

- **Standard SharedPreferences**: Rejected due to plaintext storage vulnerability.
- **Room SQLite Database**: Not required for simple secure key-value token storage, though
  supplementary caching is managed via secure shared preferences.

## Consequences

- **Benefits**: High security at rest, encryption managed transparently via Android KeyStore, and
  robust key rotation support.
- **Trade-offs**: Slight initialization overhead when generating MasterKey instances.
