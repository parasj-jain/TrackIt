# Changelog

All notable changes to **Track Expense** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.0.0] - 2026-11-20

### Added

- Initial release of **Track Expense** (TrackIt).
- Clean Architecture implementation with Presentation, Domain, Data, and Core layers.
- Jetpack Compose and Material 3 UI design system.
- Authentication module supporting Login, Registration, Google Sign-In, and Biometric App Lock.
- Secure local persistence using `EncryptedSharedPreferences` and Android KeyStore.
- Robust OkHttp `AuthInterceptor` supporting automatic token refresh on HTTP 401 and session expiry
  handling (`SessionExpiredEvent`) on HTTP 403.
- Dashboard with financial summary, recent transactions, quick actions, and hot category breakdown.
- Full CRUD operations for Transactions with Paging 3 pagination (`TransactionPagingSource`) and
  multi-criteria filtering.
- Category management with detail analytics graphs (`compose-charts`).
- Budget creation, listing, and allocation tracking.
- Payment methods custom management (add, update, delete).
- Period-based financial insights and charts.
- Comprehensive unit test suite covering domain use cases, ViewModels, and network interceptors.
