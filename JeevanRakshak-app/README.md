# JeevanRakshak Android App

Android client for JeevanRakshak, built with Kotlin, Jetpack Compose, and Firebase.

## Stack

- Kotlin + Jetpack Compose
- AndroidX Navigation
- Firebase Auth + Firestore
- Google Sign-In / Credentials APIs
- MPAndroidChart for visual trends

## Requirements

- Android Studio (latest stable recommended)
- JDK 11+
- Android SDK (compileSdk 36)

## Build Configuration

- Namespace: `com.iot.jeevanrakshak`
- Min SDK: 24
- Target SDK: 36
- Java/Kotlin target: 11

## Run Locally

From Android Studio:

1. Open `JeevanRakshak-app` as a project.
2. Sync Gradle.
3. Connect device/emulator.
4. Run the `app` target.

From terminal:

```bash
cd JeevanRakshak-app
./gradlew assembleDebug
```

Windows PowerShell:

```powershell
cd JeevanRakshak-app
.\gradlew.bat assembleDebug
```

## Firebase Setup

1. Create a Firebase project.
2. Register Android app with package name `com.iot.jeevanrakshak`.
3. Place `google-services.json` inside `app/`.
4. Enable required products (Auth, Firestore).

## Notes

- Keep secrets and production config outside source control where possible.
- Use debug keystore/app IDs for development and separate production credentials.
