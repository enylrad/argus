package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.jvm.tasks.KotlinJvmTest

/** Adds Compose to a shared module. Material 3 is left out on purpose: only the design system may know it. */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<KotlinMultiplatformExtension> {
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                // Off by default in KMP libraries, and the shared resources are packaged through it.
                androidResources.enable = true
            }
            sourceSets.commonMain.dependencies {
                implementation(libs.lib("compose-runtime"))
                implementation(libs.lib("compose-foundation"))
                implementation(libs.lib("compose-ui"))
                implementation(libs.lib("compose-components-resources"))
                implementation(libs.lib("compose-ui-tooling-preview"))
            }
            // Screens are tested on the JVM, where they need neither an emulator nor fake Android classes.
            sourceSets.jvmTest.dependencies {
                implementation(libs.lib("compose-ui-test"))
                implementation(ComposePlugin.DesktopDependencies.currentOs)
            }
        }
        tasks.withType<KotlinJvmTest>().configureEach { jvmArgs(ALLOW_NATIVE_ACCESS) }

        // Android Studio draws the previews of shared code with it. It does not reach the app.
        dependencies.add("androidRuntimeClasspath", libs.lib("compose-ui-tooling"))

        extensions.configure<ComposeExtension> {
            extensions.configure<ResourcesExtension>("resources") {
                packageOfResClass = "$modulePackage.resources"
            }
        }
    }
}
