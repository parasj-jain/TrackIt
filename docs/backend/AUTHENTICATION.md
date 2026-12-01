# Authentication & Token Management

## Overview

Authentication in **Track Expense** combines secure token storage, automatic token renewal, and
proactive session expiration handling.

---

## Authentication & Token Refresh Flow (`AuthInterceptor.kt`)

```mermaid
sequenceDiagram
    participant App as App / Repository
    participant Interceptor as AuthInterceptor
    participant Server as Backend API

    App->>Interceptor: Outgoing Request (Bearer Token)
    Interceptor->>Server: Send Request
    Server-->>Interceptor: HTTP 401 Unauthorized
    Note over Interceptor,Server: Token Expired - Attempt Refresh
    Interceptor->>Server: POST /api/v1/auth/refresh (Refresh Token)
    alt Refresh Success
        Server-->>Interceptor: New Access & Refresh Tokens
        Interceptor->>App: Save New Tokens to EncryptedPrefs
        Interceptor->>Server: Retry Original Request with New Token
        Server-->>Interceptor: HTTP 200 OK
        Interceptor-->>App: Return Response
    else Refresh Failed / HTTP 403
        Server-->>Interceptor: HTTP 403 Forbidden / Refresh Error
        Interceptor->>App: Clear Tokens & Emit SessionExpiredEvent
        App->>User: Navigate to Login Screen
    end
```

---

## Key Components

- **`AuthInterceptor`**: An OkHttp Interceptor responsible for:
    1. Injecting `Authorization: Bearer <token>` into outgoing requests.
    2. Detecting HTTP 401 responses, locking execution, and refreshing tokens via
       `ApiEndPoint.refreshToken()`.
    3. Detecting HTTP 403 responses or refresh failures, clearing stored credentials, and emitting
       `SessionExpiredEvent`.
- **`SessionExpiredEvent`**: App-wide event stream triggering automatic navigation back to the login
  screen.
