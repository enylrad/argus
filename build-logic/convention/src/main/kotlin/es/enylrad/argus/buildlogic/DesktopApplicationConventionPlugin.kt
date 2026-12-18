package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.compose.desktop.DesktopExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** A program for the computer, with the Compose libraries of the system it is built on. */
class DesktopApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        configureKtlint()
        configureDetekt("detektMain", "detektTest")

        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = ArgusJavaVersion
            targetCompatibility = ArgusJavaVersion
        }
        extensions.configure<KotlinJvmProjectExtension> {
            compilerOptions {
                jvmTarget.set(ArgusJvmTarget)
            }
        }
        extensions.configure<ComposeExtension> {
            extensions.configure<DesktopExtension>("desktop") {
                application { jvmArgs(ALLOW_NATIVE_ACCESS) }
            }
        }
        dependencies {
            add("implementation", ComposePlugin.DesktopDependencies.currentOs)
        }
    }
}
