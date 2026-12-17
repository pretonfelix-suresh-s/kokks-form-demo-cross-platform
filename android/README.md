# Kokk's Form Demo — Native Android app

A fresh native Android project built with Kotlin and Jetpack Compose. It recreates the supplied Customer Form Creator behavior without using a WebView.

## App details
- Display name: **Kokk's Form Demo**
- Application ID: `com.example.customerform`
- Minimum Android version: Android 6.0 (API 23)
- UI: Jetpack Compose / Material 3

## Included features
- Create Form entry point
- Customer name, location, email, and phone fields
- Business Development, Renewal, Maintenance, and Customer Support form types
- Dependent option dropdowns and all dynamic fields from the source form
- Text, number, date, time, dropdown, radio, and checkbox inputs
- Required-field and email validation
- Clear and demo-submit actions with formatted JSON output

Submissions are local demo output only; no server or database is configured.

## Build the APK with Android Studio
1. Open this folder in Android Studio.
2. Allow Gradle sync to finish.
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Build the APK automatically on GitHub
This project includes `.github/workflows/build-apk.yml`.
1. Create a GitHub repository and upload/push the contents of this folder to its `main` branch.
2. Open the repository's **Actions** tab and select **Build Kokk's Form Demo APK**.
3. Run the workflow (or let it run after pushing to `main`).
4. Download the `Kokks-Form-Demo-debug-apk` artifact from the completed workflow run.

The APK is not included in this source ZIP because this environment does not have the Android SDK/build tools needed to compile and verify it.
