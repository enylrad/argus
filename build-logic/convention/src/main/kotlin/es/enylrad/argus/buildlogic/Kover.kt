package es.enylrad.argus.buildlogic

import kotlinx.kover.gradle.plugin.dsl.GroupingEntityType
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

private const val MIN_COVERAGE_PERCENT = 80

/**
 * Kover fails `check` when the tests run too little of the logic of a package.
 *
 * Screens have no figure, because they are tested by what they do: composables are left out, and so are the resources
 * Compose generates, pure contract packages and generated dependency-injection wiring. The two apps only start what
 * the shared modules hold, so they are not measured.
 */
internal fun Project.configureKover() {
    pluginManager.apply("org.jetbrains.kotlinx.kover")
    extensions.configure<KoverProjectExtension> {
        reports {
            filters.excludes {
                annotatedBy("androidx.compose.runtime.Composable")
                packages("$modulePackage.resources", "$modulePackage.contract", "$modulePackage.di")
                classes("*MetroFactory*", "*MetroGraph*")
            }
            verify.rule("Logic of each package") {
                groupBy.set(GroupingEntityType.PACKAGE)
                minBound(MIN_COVERAGE_PERCENT)
            }
        }
    }
}
