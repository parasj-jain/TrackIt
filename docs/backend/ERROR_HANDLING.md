# Error Handling & Resilience

## Overview

Robust error handling is critical for financial applications. **Track Expense** implements a
standardized error handling pipeline using custom error models, error formatters, and safe execution
wrappers.

---

## Error Handling Infrastructure (`core/network/errors/`)

1. **`AppError`**: Sealed class defining categorized application errors (Network error, Server
   error, Unauthorized, Unknown).
2. **`ErrorFormatter`**: Formats raw backend error responses (`ErrorResponse`) into user-friendly
   error messages suitable for display in UI toasts and dialogs.
3. **`NetworkRepository` (`safeApiCall`)**: Wraps Retrofit API calls in a try-catch block,
   automatically mapping exceptions and HTTP error codes into a unified `Resource<T>` state (
   `Resource.Success`, `Resource.Error`, `Resource.Loading`).
