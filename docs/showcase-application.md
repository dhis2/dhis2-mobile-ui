---
id: showcase-application
title: Showcase application
sidebar_position: 3
---

# Showcase Application

The Mobile UI library includes an application that showcases all the components available in the library. This application allows you to see the components in action and understand how they can be integrated into your projects.

![](resources/showcase.png)

The showcase application runs on Android, desktop and iOS. You can download the Android version
from each release, or build any version from source.

## Downloading the Showcase Application

Each release of the Mobile UI library attaches the Android version of the Showcase application to
its **Assets** section on GitHub. A desktop JAR will also be available from the releases soon.

### Steps to Download:

1. **Visit the Releases Page**: Go to the [Mobile UI releases page](https://github.com/dhis2/dhis2-mobile-ui/releases) on GitHub.
2. **Select a Release**: Choose the release version you are interested in.
3. **Scroll to Assets**: At the bottom of the release notes, find the **Assets** section.
4. **Download the APK**: Click the `ui-components-android-<version>.apk` file.

![](resources/assets.png)

## Installing the Showcase Application on Android

1. **Transfer the APK**: Move the downloaded `.apk` file to your Android device if you downloaded it on another device.
2. **Allow installs from unknown sources**: When you open the APK, Android asks you to allow the app you are installing from (for example, your file manager or browser) to install unknown apps. Allow it.
3. **Install the APK**:
    - Open a file manager app and navigate to the `.apk` file.
    - Tap the file to begin the installation process.
    - Follow the on-screen instructions to complete the installation.

## Running the Showcase Application from Source

Clone the [Mobile UI repository](https://github.com/dhis2/dhis2-mobile-ui) and run the commands
from its root folder.

### Android

With a device connected or an emulator running:

```shell
./gradlew androidApp:installDebug
```

You can also open the project in Android Studio and run the `androidApp` configuration.

### Desktop

Requires JDK 17 or later:

```shell
./gradlew showcaseApp:run
```

### iOS

Requires a Mac with Xcode:

1. Open `iosApp/iosApp.xcodeproj` in Xcode.
2. Select the `iosApp` scheme and a simulator or a connected device.
3. Click **Run**.

## Using the Showcase Application

1. **Launch the App**: Open the Showcase application on your device.
2. **Explore Components**: Browse through the various components showcased in the app.
3. **Interactive Examples**: Interact with the components to see how they behave and respond.
