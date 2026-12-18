plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets.commonMain.dependencies {
        // A feature names its screens with it.
        api(libs.navigation3.runtime)
    }
}
