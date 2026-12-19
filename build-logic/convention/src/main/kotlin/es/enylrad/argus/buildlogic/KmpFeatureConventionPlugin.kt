package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** A feature: a shared module with screens, that hands its manifest to the graph of the app. */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("argus.kmp.library")
        pluginManager.apply("argus.kmp.compose")
        pluginManager.apply("argus.metro")
        // The key of a screen is saved when the phone closes the app.
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                implementation(project(":core:feature"))
                implementation(project(":core:designsystem"))
            }
        }
    }
}
