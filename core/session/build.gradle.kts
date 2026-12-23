plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
}

kotlin {
    sourceSets.commonMain.dependencies {
        // What the session hands out are the conclusions of the insights of the features.
        api(projects.core.feature)
        api(libs.kotlinx.coroutines.core)
    }
    sourceSets.jvmTest.dependencies {
        implementation(projects.core.testing)
    }
}
