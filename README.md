# DHIS2 Mobile UI

[![Maven Central](https://img.shields.io/maven-central/v/org.hisp.dhis.mobile/designsystem?label=maven%20central)](https://central.sonatype.com/artifact/org.hisp.dhis.mobile/designsystem)
[![CI](https://github.com/dhis2/dhis2-mobile-ui/actions/workflows/github-ci.yml/badge.svg?branch=main)](https://github.com/dhis2/dhis2-mobile-ui/actions/workflows/github-ci.yml)
[![KDoc link](https://img.shields.io/badge/API_reference-KDoc-blue)](https://dhis2.github.io/dhis2-mobile-ui/api/)
![Platforms](https://img.shields.io/badge/platforms-Android%20%C2%B7%20Desktop%20%C2%B7%20iOS-lightgrey)

----

The DHIS2 mobile design system, built with
[Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/). It provides the
theme and the UI components used to build DHIS2 mobile apps.

## Supported platforms

| Platform | Target                           |
|----------|----------------------------------|
| Android  | minSdk 23                        |
| Desktop  | JVM                              |
| iOS      | `iosArm64`, `iosSimulatorArm64`  |

## Installation

Add the dependency to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("org.hisp.dhis.mobile:designsystem:<version>")
}
```

The latest version is shown in the Maven Central badge above. For platform-specific artifacts and
the dependencies the library provides, see
[Getting started](https://developers.dhis2.org/docs/mobile/mobile-ui/getting-started).

To keep the Kotlin and Compose plugin versions in line with the design system, import the version
catalog published with each release in your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    versionCatalogs {
        create("dsLibs") {
            from("org.hisp.dhis.mobile:designsystem-catalog:<version>")
        }
    }
}
```

Then use `alias(dsLibs.plugins.composeMultiplatform)` and `implementation(dsLibs.designsystem)`.
See [Getting started](https://developers.dhis2.org/docs/mobile/mobile-ui/getting-started#version-catalog)
for everything the catalog contains.

## Usage

Wrap your content in `DHIS2Theme` and use the components:

```kotlin
DHIS2Theme {
    Button(
        state = ButtonState(
            text = "Save",
            style = ButtonStyle.FILLED,
        ),
        onClick = { /* ... */ },
    )
}
```

## Showcase app

The showcase app shows every component in the library.

![Showcase app](docs/resources/showcase.png)

**Download:** the Android APK is attached to the assets of each
[GitHub release](https://github.com/dhis2/dhis2-mobile-ui/releases). A desktop JAR will be
available from the releases soon.

**Run from source:**

- Android: `./gradlew androidApp:installDebug`
- Desktop: `./gradlew showcaseApp:run`
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme

For the full guide, see the
[Showcase application](https://developers.dhis2.org/docs/mobile/mobile-ui/showcase-application)
page in the developer portal.

## Links

- [Developer portal](https://developers.dhis2.org/docs/mobile/mobile-ui/overview): guides and documentation
- [API reference (KDoc)](https://dhis2.github.io/dhis2-mobile-ui/api/)
- [Development guide](docs/development.md): screenshot testing, Compose compiler reports and
  writing the docs

## Repository structure

| Directory      | Contents                                                    |
|----------------|-------------------------------------------------------------|
| `designsystem/` | The design system library published to Maven Central       |
| `designsystem-catalog/` | Gradle version catalog published with the design system |
| `showcaseApp/`  | Shared showcase app code (Android, Desktop and iOS)        |
| `androidApp/`   | Android entry point for the showcase app                   |
| `iosApp/`       | Xcode project, the iOS entry point for the showcase app    |
| `docs/`         | Documentation published in the DHIS2 developer portal      |
