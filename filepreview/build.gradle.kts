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

        lint {
            abortOnError = false
            warningsAsErrors = false
        }
    }

    jvm("desktop")

    // No framework binaries yet: a second static framework next to the designsystem one would
    // ship two copies of the Kotlin and Compose runtimes. The umbrella framework comes later.
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(project(":designsystem"))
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
