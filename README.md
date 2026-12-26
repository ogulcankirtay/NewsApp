# NewsApp

A multi-module Android news app in Kotlin, built on a Clean Architecture foundation with feature modules and a Ktor networking layer.

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2024%20%7C%20targetSdk%2036-3DDC84?logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.13%20(Kotlin%20DSL)-02303A?logo=gradle&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor%20Client-3.4.1-087CFA?logo=ktor&logoColor=white)
![Status](https://img.shields.io/badge/status-work%20in%20progress-orange)

## Overview

NewsApp is an early-stage Android project whose main focus so far is the **project structure**: the
codebase is split into independent Gradle modules for core layers (`domain`, `data`, `remote`,
`local`, `common`) and for user-facing features (`auth`, `home`, `profile`). Dependencies are
declared through a Gradle version catalog and wired with type-safe project accessors.

The project is under active development. The architectural skeleton and the first data flow (a
user repository backed by a Ktor HTTP client) are in place, while the news screens and the news
API integration have not been implemented yet.

## Features

Implemented so far:

- **Modular project layout** with nine Gradle modules (`app`, five `core` modules, three `feature` modules)
- **Domain layer** with a `User` model and a `UserRepository` contract
- **Data layer** with `UserRepositoryImpl` and a remote data source that fetches a user over HTTP and
  decodes the JSON response with kotlinx.serialization
- **Networking module** exposing the Ktor client (OkHttp engine) to other modules
- **Login feature** with a `LoginViewModel` that requests a user through the repository

Planned (modules exist, implementation pending):

- Login screen UI in `feature:auth`
- News feed in `feature:home`
- User profile in `feature:profile`
- Local persistence in `core:local`

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin 2.0.21 (JVM target 11) |
| Build | Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin DSL, version catalog (`libs.versions.toml`) |
| Networking | Ktor Client 3.4.1 (`ktor-client-core`, `ktor-client-okhttp`) |
| Serialization | kotlinx.serialization JSON 1.10.0 |
| Async | Kotlin coroutines (`suspend` repository functions, `viewModelScope`) |
| Presentation | AndroidX `ViewModel`, AppCompat, Material Components |
| Testing | JUnit 4, AndroidX Test, Espresso (template tests) |
| SDK | minSdk 24, targetSdk / compileSdk 36 |

## Architecture

The app follows Clean Architecture with a modular split. Feature modules depend only on
`core:domain` (models and repository interfaces) and `core:common`. `core:data` implements the
domain contracts and delegates to `core:remote` (Ktor) and `core:local`. The `app` module assembles
every core and feature module.

```mermaid
flowchart LR
    App["app"] --> Features["feature: auth / home / profile"]
    Features --> Domain["core:domain<br/>models + repository interfaces"]
    App --> Data["core:data<br/>repository implementations"]
    Data --> Domain
    Data --> Remote["core:remote<br/>Ktor HttpClient"]
    Data --> Local["core:local<br/>local storage"]
    Features --> Common["core:common"]
    Data --> Common
```

## Package structure

```
NewsApp/
├── app/                      # Application module, assembles all modules
├── core/
│   ├── common/               # Shared utilities and resources
│   ├── domain/               # model/User, repository/UserRepository
│   ├── data/                 # datasource/UserRemoteDataSource(Impl), repository/UserRepositoryImpl
│   ├── remote/               # Rest/HttpClient (Ktor)
│   └── local/                # Local data source (placeholder)
├── feature/
│   ├── auth/                 # login/LoginScreen, login/LoginViewModel
│   ├── home/                 # News feed (placeholder)
│   └── profile/              # Profile (placeholder)
└── gradle/libs.versions.toml # Version catalog
```

Base package: `com.oglcnkrty`.

## Getting started

### Prerequisites

- A recent Android Studio release that supports AGP 8.13
- JDK 17 to run Gradle (the source code targets Java 11)
- Android SDK Platform 36

### API key

The current code does not use a news API or an API key yet. The remote data source points to a
placeholder endpoint (`www.example.com/user/{id}`). When a news API is added, keep its key out of
version control, for example in `local.properties`, and expose it to the code through `BuildConfig`.

### Build and run

```bash
git clone https://github.com/ogulcankirtay/NewsApp.git
cd NewsApp
./gradlew assembleDebug
```

Or open the project in Android Studio, let Gradle sync, and run the `app` configuration on an
emulator or device running Android 7.0 (API 24) or newer.

> Note: the project is a work in progress. The app module does not declare a launcher activity yet,
> and parts of the login feature are still being written, so the build may not succeed until those
> pieces are finished.

## Screenshots

<!-- Add screenshots here once the news screens are implemented, e.g.:
<p align="center">
  <img src="docs/screenshots/home.png" width="250" />
  <img src="docs/screenshots/login.png" width="250" />
</p>
-->

## Author

Developed by [Oğulcan Kırtay](https://github.com/ogulcankirtay)
