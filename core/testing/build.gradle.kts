plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
}

kotlin {
    sourceSets.commonMain.dependencies {
        // What the drawn face gives is one of its observations.
        api(projects.core.vision)
    }
}
