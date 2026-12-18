package es.enylrad.argus.buildlogic

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Project
import org.gradle.api.artifacts.component.ProjectComponentIdentifier
import org.gradle.api.tasks.WriteProperties
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/**
 * Lends `quality` the manifest of the build anybody can install, and the list of the modules inside it.
 *
 * Both are taken from what Gradle produces and not from what is written in a file, so what a library or another module
 * adds is there too.
 */
internal fun Project.lendPublishedBuild() {
    val publishedBuild = configurations.consumable("publishedBuild")
    extensions.configure<ApplicationAndroidComponentsExtension> {
        onVariants(selector().withBuildType("release")) { variant ->
            val components = variant.runtimeConfiguration.incoming.resolutionResult
            val modules = provider {
                components.allComponents.map { it.id }.filterIsInstance<ProjectComponentIdentifier>()
                    .joinToString(",") { it.projectPath }
            }
            val writeModules = tasks.register<WriteProperties>("writePublishedModules") {
                destinationFile.set(layout.buildDirectory.file("published-build/modules.properties"))
                property("modules", modules)
            }
            publishedBuild.configure {
                outgoing.artifact(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
                outgoing.artifact(writeModules.flatMap { it.destinationFile })
            }
        }
    }
}
