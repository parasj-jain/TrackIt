# Release Process

## Signing Configuration

Release builds are signed using release keystore properties configured in `local.properties` or
environment variables:

- `RELEASE_STORE_FILE`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

---

## Building Release Artifacts

- **Build Release App Bundle (AAB)**:
  ```bash
  ./gradlew :app:bundleRelease
  ```
- **Build Release APK**:
  ```bash
  ./gradlew :app:assembleRelease
  ```

---

## R8 & ProGuard Optimization

Release builds enable R8 code shrinking and optimization using rules defined in
`app/proguard-rules.pro`.
