import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

version = rootProject.version
group = rootProject.group

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.dokka)
    id("convention.publication")
    alias(libs.plugins.cyclonedx)
}

kotlin {
    jvmToolchain(17)

    android {
        namespace = "org.hisp.dhis.mobile.ui.filepreview"
        compileSdk = (findProperty("android.compileSdk") as String).toInt()
        minSdk = (findProperty("android.minSdk") as String).toInt()

        // Compose resources (strings) are packaged as Android assets.
        androidResources {
            enable = true
        }

        // PdfRenderer and BitmapFactory need a real device: generators are tested on one.
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        lint {
            abortOnError = false
            warningsAsErrors = false
        }
    }

    jvm("desktop")

    val xcf = XCFramework()

    // Exports designsystem so this framework is the umbrella: an iOS app that needs previews
    // links only filepreview.xcframework, never both, or it would ship two copies of the Kotlin
    // and Compose runtimes with incompatible types.
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = "filepreview"
            isStatic = true
            export(project(":designsystem"))
            xcf.add(this)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":designsystem"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.components.resources)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.kotlinx.coroutines.test)
        }

        getByName("desktopMain").dependencies {
            implementation(libs.pdfbox)
        }

        getByName("desktopTest").dependencies {
            implementation(libs.compose.ui.test.junit4)
            implementation(compose.desktop.currentOs)
        }
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("DHIS2 Mobile UI file preview")
        }
    }
}

tasks.cyclonedxDirectBom {
    // Only include the runtime dependencies of the published targets
    includeConfigs =
        listOf(
            "androidReleaseRuntimeClasspath",
            "desktopRuntimeClasspath",
            "ios(X64|Arm64|SimulatorArm64)CompileKlibraries",
        )
}

dokka {
    moduleName.set("Mobile UI file preview")

    pluginsConfiguration.html {
        customAssets.from(file("../assets/logo-icon.svg"))
    }
}
