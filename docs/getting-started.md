---
id: getting-started
title: Getting started
sidebar_position: 2
---

# Getting started

**DHIS2 Mobile UI library** is
a [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/) DHIS2 design system
library for [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and Android
applications.

## DHIS2 UI Library Principles

**DHIS2 Mobile UI library** is an open source design system for building DHIS2 Android and more
mobile targets in the future. The system is based on a foundation of principles, patterns, and
guidelines for designing user-friendly apps. A reusable component library provides the building
blocks to develop DHIS2 apps with consistent user experience.

The UI library is more than just a collection of components, there also are principles, such as
predefined colors, layout, typography, icons and patterns. You can find all of these in
the [DHIS2 UI documentation](https://ui.dhis2.nu/).

## 1. Installation

Replace `<version>` in the snippets below with the latest version published on
[Maven Central](https://central.sonatype.com/artifact/org.hisp.dhis.mobile/designsystem).

### Android

In the module **build.gradle.kts**:

```kotlin
dependencies {
    implementation("org.hisp.dhis.mobile:designsystem-android:<version>")
}
```

### Desktop

In the module **build.gradle.kts**:

```kotlin
dependencies {
    implementation("org.hisp.dhis.mobile:designsystem-desktop:<version>")
}
```

### Multiplatform project

In the module **build.gradle.kts**:

```kotlin
dependencies {
    implementation("org.hisp.dhis.mobile:designsystem:<version>")
}
```

### Dependencies provided by the design system

The design system exposes the following libraries as `api` dependencies, so they are on your
compile classpath as soon as you add the design system. Their types are part of the design
system's public API.

| Library                                                                  | Targets |
|--------------------------------------------------------------------------|---------|
| `org.jetbrains.compose.runtime:runtime`                                  | All     |
| `org.jetbrains.compose.foundation:foundation`                            | All     |
| `org.jetbrains.compose.ui:ui`                                            | All     |
| `org.jetbrains.compose.material3:material3`                              | All     |
| `org.jetbrains.compose.components:components-resources`                  | All     |
| `org.jetbrains.compose.material:material-icons-extended`                 | All     |

Remove your own declarations of these libraries and use the versions that come with the design
system. If you declare them yourself with a different version, Gradle resolves the highest version
at runtime, which may not be the version you compile against.

### Version catalog

Gradle plugin versions are not passed along as dependencies. To keep the Kotlin, Compose compiler
and Compose Multiplatform plugins in line with the design system, import the version catalog that
is published with every release, with the same version as the library.

In **settings.gradle.kts**:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("dsLibs") {
            from("org.hisp.dhis.mobile:designsystem-catalog:<version>")
        }
    }
}
```

In the module **build.gradle.kts**:

```kotlin
plugins {
    alias(dsLibs.plugins.composeCompiler)
    alias(dsLibs.plugins.composeMultiplatform)
}

dependencies {
    implementation(dsLibs.designsystem)
}
```

The catalog contains:

| Kind      | Aliases                                                                                                                                                                                                  |
|-----------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Versions  | `designsystem`, `kotlin`, `compose`, `composeMaterial3`, `composeMaterialIcons`                                                                                                                          |
| Libraries | `designsystem`, `compose-runtime`, `compose-foundation`, `compose-ui`, `compose-ui-tooling-preview`, `compose-components-resources`, `compose-material3`, `compose-material-icons-extended` |
| Bundles   | `compose-common`                                                                                                                                                                                         |
| Plugins   | `kotlinMultiplatform`, `composeCompiler`, `composeMultiplatform`                                                                                                                                         |

A settings file takes one `from(...)` per catalog, so add it as a second catalog next to your
own `libs`. Catalogs are resolved while Gradle reads the settings, so a `-SNAPSHOT` catalog is not
refreshed like other snapshot dependencies: use a release version, or run Gradle with
`--refresh-dependencies` after a new snapshot is published.

## 2. Usage

```kotlin 
setContent {
    DHIS2Theme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = SurfaceColor.Container
        ) {
            Button(
                text = provideStringResource("show_more"),
                icon = {
                    Icon(
                        painter = provideDHIS2Icon(resourceName = "dhis2_blood_a_n_positive"),
                        contentDescription = ""
                    )
                },
                style = ButtonStyle.KEYBOARDKEY
            ) {}
        }
    }
}
```
