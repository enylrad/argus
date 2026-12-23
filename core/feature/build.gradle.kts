plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets.commonMain.dependencies {
        // A detector reads observations.
        api(projects.core.vision)
        // A feature names its screens with it.
        api(libs.navigation3.runtime)
    }
    sourceSets.jvmTest.dependencies {
        implementation(projects.core.testing)
    }
}
