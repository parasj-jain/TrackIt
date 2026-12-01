# Security Architecture

## Overview

Security is a foundational pillar of **Track Expense**. Financial records demand robust protection
against unauthorized physical and remote access.

---

## Security Layers

### 1. Secure Local Storage (`EncryptedSharedPreferences`)

- Sensitive authentication tokens and user preferences are encrypted using
  `EncryptedSharedPreferences` backed by Android KeyStore (`MasterKey` with `AES256_GCM_SPEC`
  encryption scheme).
- Prevents plaintext data extraction on rooted or compromised devices.

### 2. Network Security & Token Management

- All API communications enforce HTTPS/TLS encryption.
- **`AuthInterceptor`** automatically manages bearer authorization tokens, intercepting HTTP 401
  responses to execute token refresh requests synchronously, and HTTP 403 responses to trigger
  automatic logout and `SessionExpiredEvent`.

### 3. Biometric Authentication & App Lock

- Integration with `androidx.biometric` allows users to lock the application behind fingerprint or
  facial recognition.
- `AppLockManager` manages app background timeout states and biometric challenge prompts.
