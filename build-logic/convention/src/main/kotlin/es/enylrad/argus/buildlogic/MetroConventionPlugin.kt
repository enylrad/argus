package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

/** A module that hands pieces to the graph of the app, such as a feature. */
class MetroConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureMetro()
}
