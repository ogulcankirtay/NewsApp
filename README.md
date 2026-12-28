# NewsApp

A multi-module Android news app in Kotlin, built with Clean Architecture, Jetpack Compose and a Ktor networking layer.

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2024%20%7C%20targetSdk%2036-3DDC84?logo=android&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor%20Client-3.4.1-087CFA?logo=ktor&logoColor=white)

## Overview

NewsApp shows the latest headlines by category. The codebase is split into independent Gradle modules
for core layers (`domain`, `data`, `remote`, `local`, `common`) and for user-facing features
(`auth`, `home`, `profile`). Dependencies are declared through a Gradle version catalog, wired with
type-safe project accessors, and connected at runtime with Koin.

## Features

- **Login** with a demo account from [DummyJSON](https://dummyjson.com/docs/auth). The session is
  kept until the user signs out.
- **News feed** from [GNews](https://gnews.io) with nine categories and pull-to-refresh. Turkish
  devices get news from Turkey, other devices get US news in English.
- **Article detail** with a button that opens the full article in the browser
- **Saved headlines**: the last downloaded news stay readable without a connection. Headlines newer
  than 15 minutes are not downloaded again on their own, to save the daily API quota.
- **Profile** with the user's details and sign-out
- **Share** an article from the detail screen
- Skeleton loading, empty and error states with a retry button
- Light and dark theme, large font sizes, side navigation on wide screens, English and Turkish texts

DummyJSON is a public test service with fake users. Replace `UserRemoteDataSourceImpl` with a real
backend before using the login for anything else.

## Screenshots

These were taken against a local mock server, so the headlines are sample data.

<p align="center">
  <img src="docs/screenshots/sign_in.png" width="19%" alt="Login screen" />
  <img src="docs/screenshots/feed_light.png" width="19%" alt="News feed" />
  <img src="docs/screenshots/feed_dark.png" width="19%" alt="News feed in dark theme" />
  <img src="docs/screenshots/article.png" width="19%" alt="Article detail" />
  <img src="docs/screenshots/account.png" width="19%" alt="Profile" />
</p>

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin 2.3.10 (JVM target 11) |
| Build | Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin DSL, version catalog (`libs.versions.toml`) |
| UI | Jetpack Compose, Material 3, Navigation Compose, Coil |
| Presentation | AndroidX `ViewModel`, `StateFlow` |
| Dependency injection | Koin |
| Networking | Ktor Client (OkHttp engine), kotlinx.serialization |
| Local storage | Room (headlines), DataStore (session) |
| Testing | JUnit 4, coroutines-test, Ktor MockEngine, Compose UI test |

## Architecture

The app follows Clean Architecture with a modular split. Feature modules depend only on
`core:domain` (models and repository interfaces) and `core:common`. `core:data` implements the
domain contracts and delegates to `core:remote` (Ktor) and `core:local`. The `app` module assembles
every core and feature module and holds the navigation.

```mermaid
flowchart LR
    App["app"] --> Features["feature: auth / home / profile"]
    Features --> Domain["core:domain<br/>models + repository interfaces"]
    App --> Data["core:data<br/>repository implementations"]
    Data --> Domain
    Data --> Remote["core:remote<br/>Ktor HttpClient, API key"]
    Data --> Local["core:local<br/>Room + DataStore"]
    Features --> Common["core:common<br/>errors + shared UI"]
    Data --> Common
    Domain --> Common
```

The data layer turns expected failures into an `AppException`, and the screens show the matching
message. The feed always reads from Room; a refresh only replaces the stored rows.

## Getting started

### Prerequisites

- A recent Android Studio release that supports AGP 8.13
- JDK 17 or 21 to run Gradle. Gradle 8.13 does not run on JDK 24 or newer, so set `JAVA_HOME` if
  that is your default.
- Android SDK Platform 36

### API key

1. Get a free key at [gnews.io](https://gnews.io). The free plan is for non-commercial use, allows
   100 requests a day, and delays articles by 12 hours.
2. Add it to `local.properties` in the project root. Git ignores this file.

   ```properties
   gnews.apiKey=YOUR_KEY
   ```

3. Rebuild the app.

The project builds without a key too; the feed then explains that the key is missing. The key ends
up inside the APK, so do not publish an APK built with a key you want to keep private.

### Build and run

```bash
git clone https://github.com/ogulcankirtay/NewsApp.git
cd NewsApp
./gradlew assembleDebug
```

Or open the project in Android Studio and run the `app` configuration on an emulator or device with
Android 7.0 (API 24) or newer. Sign in with the demo account shown on the login screen.

### Tests

```bash
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # database and login screen tests, needs a device
```

## Author

Developed by [Oğulcan Kırtay](https://github.com/ogulcankirtay)
