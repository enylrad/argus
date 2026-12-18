package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.compose.desktop.DesktopExtension

/** A program for the computer, with the Compose libraries of the system it is built on. */
class DesktopApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureJvm()
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        configureKtlint()
        configureDetekt("detektMain", "detektTest")
        configureMetroGraph()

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
