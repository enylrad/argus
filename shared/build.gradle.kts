plugins {
    alias(libs.plugins.argus.kmp.library)
    alias(libs.plugins.argus.kmp.compose)
    alias(libs.plugins.argus.metro)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(projects.core.feature)
        implementation(projects.core.designsystem)
        implementation(libs.navigation3.ui)

        // The features of every build, one line each. With `api`, because the graph of each app has to see them.
        api(projects.feature.settings)
    }
}
