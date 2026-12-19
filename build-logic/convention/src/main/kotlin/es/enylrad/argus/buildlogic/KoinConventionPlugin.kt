package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** A shared module that hands pieces to the graph of the app, such as a feature. */
class KoinConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKoin()
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                koinLibraries.forEach { implementation(it) }
            }
        }
    }
}
