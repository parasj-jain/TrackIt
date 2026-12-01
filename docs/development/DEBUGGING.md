# Debugging Guide

## Logging (`core/logging/`)

- **Timber**: Used for structured application logging across debug and release builds.
- **CrashlyticsTree**: Custom Timber tree reporting non-fatal errors and crash logs to Firebase
  Crashlytics.

---

## Common Debugging Workflows

- **Network Interception**: Inspect HTTP requests and responses by reviewing Logcat output or
  attaching OkHttp logging interceptor (`HttpLoggingInterceptor`).
- **State Flow Inspection**: Use Turbine in unit tests or Compose inspection tools to verify state
  transitions in ViewModels.
