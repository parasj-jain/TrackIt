# Build and Run Guide

## Gradle Commands

- **Build Debug APK**:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Install Debug APK on Device / Emulator**:
  ```bash
  ./gradlew :app:installDebug
  ```
- **Run Unit Tests**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Clean Project**:
  ```bash
  ./gradlew clean
  ```

---

## Build Variants

- **Debug**: Includes debug logging, `.debug` application ID suffix, debuggable flag enabled, and
  test signing config.
- **Release**: Includes R8 code minimization (`isMinifyEnabled = true`), resource shrinking (
  `isShrinkResources = true`), and release signing configuration.
