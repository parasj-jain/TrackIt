# Development Setup

## Prerequisites

- **Android Studio**: Ladybug, Koala, or newer.
- **JDK**: JDK 11 or JDK 17.
- **Android SDK**: Compile SDK 37, Min SDK 26, Target SDK 35.
- **Gradle**: Gradle 8.x (managed via Gradle wrapper).

---

## Environment Configuration (`local.properties`)

Create a `local.properties` file in the project root directory and configure required build secrets:

```properties
BASE_URL="https://your-api-base-url.com/"
WEBSITE_URL="https://your-website.com/"
TERM_CONDITION_URL="https://your-website.com/terms"
POLICIES_URL="https://your-website.com/privacy"
SHARED_PREF_NAME="track_expense_secure_prefs"
GOOGLE_SIGN_IN_CLIENT_ID="your_google_client_id.apps.googleusercontent.com"
```
