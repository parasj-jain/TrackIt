# Testing Guide

## Overview

**Track Expense** maintains a rigorous unit test suite covering domain use cases, ViewModels, and
network interceptors.

---

## Testing Stack

- **JUnit 4 / 5**: Test assertion framework.
- **Kotlinx Coroutines Test**: Standard dispatcher control for asynchronous coroutine execution.
- **Turbine**: Flow testing library for validating `StateFlow` and `SharedFlow` emissions.
- **MockK**: Mocking library for isolating repository and use case dependencies.

---

## Running Tests

Execute all unit tests via Gradle:

```bash
./gradlew testDebugUnitTest
```
