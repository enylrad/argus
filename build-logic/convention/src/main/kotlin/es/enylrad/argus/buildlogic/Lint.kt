package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.Lint

/** Android Lint refuses any warning, except what only says that a newer version exists. */
internal fun Lint.refuseWarnings() {
    warningsAsErrors = true
    // The Android plugin is raised together with Kotlin and Gradle, to a set that Kotlin documents as tested.
    disable += "AndroidGradlePluginVersion"
    // They depend on the day and not on the change: as errors, they would stop a pull request that did nothing wrong.
    informational += listOf("GradleDependency", "NewerVersionAvailable")
}
