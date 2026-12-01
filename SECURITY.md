# Security Policy

## Supported Versions

The following versions of **Track Expense** are currently supported with security updates:

| Version | Supported          |
|---------|--------------------|
| 1.0.x   | :white_check_mark: |

---

## Reporting a Vulnerability

We take security seriously. If you discover a security vulnerability within **Track Expense**,
please report it responsibly by contacting the project maintainers directly or opening a
confidential security advisory.

Please do not disclose security-related issues publicly until they have been addressed by the
maintainers.

---

## Security Practices

- **Encrypted Storage**: Sensitive credentials, access tokens, and refresh tokens are stored
  securely using `EncryptedSharedPreferences` backed by Android KeyStore (AES256_GCM encryption
  scheme).
- **Network Security**: All network communications are encrypted via HTTPS/TLS. OkHttp
  `AuthInterceptor` manages bearer token authentication securely.
- **Biometric Protection**: Optional biometric authentication (`androidx.biometric`) and App Lock
  protect user financial data from unauthorized physical access.
- **Secret Management**: API keys, signing secrets, and client IDs are excluded from version control
  and injected via `local.properties` and Gradle `buildConfigField`.
