# Local Storage & Database Schema

## Overview

**Track Expense** utilizes a secure local storage strategy centered around *
*`EncryptedSharedPreferences`** (`androidx.security.crypto`) rather than a local relational
database, ensuring that sensitive user tokens, configuration preferences, and session states are
securely encrypted at rest.

---

## Persistence Architecture (`core/persistence/`)

- **`SharedPref`**: Interface defining contract methods for reading and writing secure preference
  key-value pairs (auth tokens, user settings, app lock state).
- **`SharedPrefImpl`**: Thread-safe singleton implementation utilizing `EncryptedSharedPreferences`
  backed by Android KeyStore (`MasterKey` with `AES256_GCM_SPEC` encryption scheme).
- **Data Migration & Recovery**: Includes automatic migration logic for legacy unencrypted
  preferences and corruption recovery mechanisms.

---

## Stored Data Keys & Schemas

| Key / Preference    | Type    | Description                                  |
|---------------------|---------|----------------------------------------------|
| `access_token`      | String  | Bearer token for authenticated API requests  |
| `refresh_token`     | String  | Token used to renew expired access tokens    |
| `user_id`           | String  | Unique identifier for the authenticated user |
| `is_logged_in`      | Boolean | Flag indicating active user session          |
| `biometric_enabled` | Boolean | Preference for biometric unlock protection   |
| `app_lock_enabled`  | Boolean | Preference for app lock security             |
