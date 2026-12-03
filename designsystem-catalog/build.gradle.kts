version = rootProject.version
group = rootProject.group

plugins {
    `version-catalog`
    id("convention.publication")
}

/**
 * Curated, consumer-facing version catalog published next to the design system.
 *
 * Only entries a consumer needs to stay aligned with the design system are declared here. Every
 * version is read from gradle/libs.versions.toml, so the published catalog cannot drift from the
 * versions the design system is built with. Internal tooling (AGP, ktlint, dokka, paparazzi,
 * nexus, cyclonedx, sonarqube) and internal implementation libraries are left out on purpose.
 *
 * Every alias is part of the public contract: renaming or removing one breaks consumers.
 */
catalog {
    versionCatalog {
        version("designsystem", project.version.toString())
        version("kotlin", libs.versions.kotlin.get())
        version("compose", libs.versions.compose.get())
        version("composeMaterial3", libs.versions.composeMaterial3.get())
        version("composeMaterialIcons", libs.versions.composeMaterialIcons.get())

        library("designsystem", "org.hisp.dhis.mobile", "designsystem")
            .versionRef("designsystem")

        library("compose-runtime", "org.jetbrains.compose.runtime", "runtime")
            .versionRef("compose")
        library("compose-foundation", "org.jetbrains.compose.foundation", "foundation")
            .versionRef("compose")
        library("compose-ui", "org.jetbrains.compose.ui", "ui")
            .versionRef("compose")
        library("compose-ui-tooling-preview", "org.jetbrains.compose.ui", "ui-tooling-preview")
            .versionRef("compose")
        library("compose-components-resources", "org.jetbrains.compose.components", "components-resources")
            .versionRef("compose")
        library("compose-material3", "org.jetbrains.compose.material3", "material3")
            .versionRef("composeMaterial3")
        library("compose-material-icons-extended", "org.jetbrains.compose.material", "material-icons-extended")
            .versionRef("composeMaterialIcons")

        bundle(
            "compose-common",
            listOf(
                "compose-runtime",
                "compose-foundation",
                "compose-ui",
                "compose-material3",
                "compose-components-resources",
            ),
        )

        plugin("kotlinMultiplatform", "org.jetbrains.kotlin.multiplatform").versionRef("kotlin")
        plugin("composeCompiler", "org.jetbrains.kotlin.plugin.compose").versionRef("kotlin")
        plugin("composeMultiplatform", "org.jetbrains.compose").versionRef("compose")
    }
}

// Maven Central requires sources and Javadoc jars for any non-pom packaging. The catalog has no
// sources, so it ships an empty sources jar; the Javadoc jar comes from convention.publication.
val emptySourcesJar =
    tasks.register<Jar>("emptySourcesJar") {
        group = "publishing"
        description = "Assembles the empty sources jar that Maven Central requires for the catalog."
        archiveClassifier.set("sources")
    }

publishing {
    publications {
        create<MavenPublication>("versionCatalog") {
            artifactId = "designsystem-catalog"
            from(components["versionCatalog"])
            artifact(emptySourcesJar)
        }
    }
}
