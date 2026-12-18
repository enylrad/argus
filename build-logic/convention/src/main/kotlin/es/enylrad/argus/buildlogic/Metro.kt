package es.enylrad.argus.buildlogic

import dev.zacsweers.metro.gradle.DiagnosticSeverity
import dev.zacsweers.metro.gradle.ExperimentalMetroGradleApi
import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Metro joins the pieces of the app when it is compiled: one that is missing does not compile. */
internal fun Project.configureMetro() {
    pluginManager.apply("dev.zacsweers.metro")
    extensions.configure<MetroPluginExtension> {
        // Otherwise a feature that is not public would be left out of the app without a word.
        nonPublicContributionSeverity.set(DiagnosticSeverity.ERROR)
    }
}

/** For the modules that start the app, which complete its graph with the features of each build. */
@OptIn(ExperimentalMetroGradleApi::class)
internal fun Project.configureMetroGraph() {
    configureMetro()
    extensions.configure<MetroPluginExtension> {
        // Otherwise a feature that another module keeps to itself would be left out of the app without a word.
        hiddenDependencies { checkOnCompile.set(true) }
    }
}
