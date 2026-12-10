---
id: getting-started
title: Getting started
sidebar_position: 2
---

# Getting started

**DHIS2 Mobile UI library** is the open source DHIS2 design system for
[Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/). It runs on Android,
Desktop (JVM) and iOS, and gives you the building blocks to develop DHIS2 apps with a consistent
user experience.

The library is more than a collection of components: it also follows the DHIS2 design principles,
such as predefined colors, layout, typography, icons and patterns. You can find all of these in
the [DHIS2 UI documentation](https://ui.dhis2.nu/).

## 1. Requirements

| Platform | Requirement                                                             |
|----------|-------------------------------------------------------------------------|
| Android  | `minSdk 23`                                                             |
| Desktop  | JVM 17 or later                                                         |
| iOS      | `iosArm64` and `iosSimulatorArm64`, from a Kotlin Multiplatform module  |

The library is built with a specific Kotlin and Compose Multiplatform version, which changes from
one release to the next. The [version catalog](#version-catalog) published with each release gives
you the exact versions, so your project can use the same ones. You can also check them in
[libs.versions.toml](https://github.com/dhis2/dhis2-mobile-ui/blob/main/gradle/libs.versions.toml).

## 2. Installation

The artifacts are published on Maven Central. Make sure `mavenCentral()` is in your repositories,
in **settings.gradle.kts**:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
```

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
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("org.hisp.dhis.mobile:designsystem:<version>")
        }
    }
}
```

Gradle picks the right artifact for each target of your project.

### iOS

There is no separate iOS artifact to add from Xcode. Add the multiplatform artifact to the
`commonMain` (or `iosMain`) source set of the Kotlin Multiplatform module that your iOS app uses,
as shown in [Multiplatform project](#multiplatform-project). The design system is then part of the
framework that module builds for Xcode.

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

## 3. Usage

Wrap your content in `DHIS2Theme` and use the components inside it. This composable works on every
platform:

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.resource.provideDHIS2Icon
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.SurfaceColor

@Composable
fun App() {
    DHIS2Theme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = SurfaceColor.Container,
        ) {
            Button(
                state = ButtonState(
                    text = provideStringResource("show_more"),
                    style = ButtonStyle.FILLED,
                ),
                icon = {
                    Icon(
                        painter = provideDHIS2Icon("dhis2_blood_a_n_positive"),
                        contentDescription = null,
                    )
                },
                onClick = { /* ... */ },
            )
        }
    }
}
```

Then show it from the entry point of each platform. For example, on Android:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}
```

On Desktop, call `App()` inside the `Window` of your `application { }` block. On iOS, call it from
the `ComposeUIViewController { }` that your Kotlin module exposes to Swift.

## 4. Next steps

- [Showcase application](./showcase-application.md): see every component in action.
- [Design system](./design-system.md): learn about the theme, colors, typography and components.
- [API](./api.md): browse the API reference.
