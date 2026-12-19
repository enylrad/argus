import org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask

plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.koin.compiler) apply false
    alias(libs.plugins.ktlint)
}

ktlint {
    version.set(libs.versions.ktlint)
}

// After a failure it looks at everything again, as in the modules (`Ktlint.kt` of build-logic).
tasks.withType<KtLintCheckTask>().configureEach {
    val reports = layout.buildDirectory.dir("reports/ktlint").get().asFileTree.matching { include("*Check/*.txt") }
    outputs.upToDateWhen { reports.none { it.length() > 0 } }
}

// The modules check themselves. The scripts of the root and build-logic, a build of its own, are checked from here.
tasks.check { dependsOn(tasks.ktlintCheck, gradle.includedBuild("build-logic").task(":convention:test")) }
tasks.ktlintCheck { dependsOn(gradle.includedBuild("build-logic").task(":convention:ktlintCheck")) }
tasks.ktlintFormat { dependsOn(gradle.includedBuild("build-logic").task(":convention:ktlintFormat")) }
