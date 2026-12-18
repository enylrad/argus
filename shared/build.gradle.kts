plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(projects.core.designsystem)
    }
}
