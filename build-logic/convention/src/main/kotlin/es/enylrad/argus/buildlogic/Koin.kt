package es.enylrad.argus.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.koin.compiler.plugin.KoinGradleExtension

/** What a module needs to hand pieces to Koin, and to start it. */
internal val Project.koinLibraries: List<Provider<MinimalExternalModuleDependency>>
    get() = listOf(libs.lib("koin-core"), libs.lib("koin-annotations"))

/** Koin joins the pieces when the app starts. Its plugin looks at them before: one that is missing does not compile. */
internal fun Project.configureKoin() = pluginManager.apply("io.insert-koin.compiler.plugin")

/** For the modules that start the app, where the whole graph of each build is checked. */
internal fun Project.configureKoinGraph() {
    configureKoin()
    dependencies {
        koinLibraries.forEach { add("implementation", it) }
    }
    extensions.configure<KoinGradleExtension> {
        // Otherwise a feature that another module keeps to itself would be left out of the app without a word.
        hiddenDependencyCheck.set("error")
    }
}
