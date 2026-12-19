pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Argus"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":androidApp")
include(":panelApp")
include(":quality")
include(":shared")
include(":trial")

// Every folder of core/ and feature/ with a build file is a module, so removing one leaves nothing behind here.
for (group in listOf("core", "feature")) {
    rootDir.resolve(group).listFiles().orEmpty()
        .filter { folder -> folder.resolve("build.gradle.kts").exists() }
        .sorted()
        .forEach { folder -> include(":$group:${folder.name}") }
}
