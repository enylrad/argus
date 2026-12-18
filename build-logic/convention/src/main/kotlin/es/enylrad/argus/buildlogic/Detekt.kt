package es.enylrad.argus.buildlogic

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

/**
 * detekt looks for complexity and common mistakes on `check`: its default rules, with the changes in
 * `config/detekt/detekt.yml`.
 *
 * The `detekt` task reads every source set, iOS included, but skips the rules that need to know types. [typedTasks] are
 * the ones that compile the code and run those rules too.
 */
internal fun Project.configureDetekt(vararg typedTasks: String) {
    pluginManager.apply("dev.detekt")
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        // By default it only looks at `src/main` and `src/test`, which a shared module does not have.
        source.setFrom("src")
    }
    // The resources Compose generates are part of a compilation, but nobody writes them.
    val generated = layout.buildDirectory.get().asFile
    tasks.withType<Detekt>().configureEach { exclude { it.file.startsWith(generated) } }
    tasks.named("check") { dependsOn(*typedTasks) }
}
