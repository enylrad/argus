package es.enylrad.argus.buildlogic

import org.gradle.api.Project
import org.gradle.api.tasks.JavaExec
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget

private const val PIT = "org.pitest.mutationtest.commandline.MutationCoverageReport"

/**
 * `faults` puts faults on purpose in the logic of a module, one at a time, and fails when its tests notice too few.
 *
 * [PIT](https://pitest.org) puts them in the code of the JVM and runs the tests of the JVM. It is called from here
 * because its Gradle plugin only knows modules of Java. `check` leaves it out because it is slower:
 * the hook of `git push` and CI ask for it. `docs/WORKFLOW.md` says which faults mean nothing in Kotlin.
 */
internal fun Project.configureFaults() {
    val jvm = extensions.getByType<KotlinMultiplatformExtension>().targets.withType(KotlinJvmTarget::class.java)
    val pit = configurations.dependencyScope("pit")
    val pitClasspath = configurations.resolvable("pitClasspath") { extendsFrom(pit.get()) }
    dependencies { add(pit.name, libs.lib("pitest")) }

    jvm.configureEach {
        val main = compilations.getByName("main")
        val test = compilations.getByName("test")
        val classes = main.output.classesDirs
        val report = layout.buildDirectory.file("reports/faults/mutations.xml")
        val modulePackage = modulePackage

        val putFaults = tasks.register<JavaExec>("putFaults") {
            description = "Runs the tests once for each fault that PIT puts in the code."
            mainClass.set(PIT)
            classpath(test.output.allOutputs, test.runtimeDependencyFiles, pitClasspath)
            inputs.files(classes).withPropertyName("mutableClasses")
            outputs.file(report).optional()
            // Without faults to put, PIT writes nothing, and the last report would stay.
            doFirst { report.get().asFile.delete() }
            argumentProviders.add {
                listOf(
                    "--mutableCodePaths=${classes.files.joinToString(",")}",
                    "--targetClasses=$modulePackage.*",
                    // What Compose generates, and a copy of the interfaces for old Java, which nobody calls.
                    "--excludedClasses=$modulePackage.resources.*,*\$DefaultImpls",
                    "--features=+FANN(annotation[Composable])",
                    // The checks of null that Kotlin adds by itself.
                    "--avoidCallsTo=kotlin.jvm.internal",
                    "--sourceDirs=src",
                    "--reportDir=${report.get().asFile.parent}",
                    "--outputFormats=XML",
                    "--timestampedReports=false",
                    "--failWhenNoMutations=false",
                    "--verbosity=SILENT",
                    "--threads=${(Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)}",
                )
            }
        }
        tasks.register<FaultsCheck>("faults") {
            group = VERIFICATION_GROUP
            description = "Fails when the tests do not notice enough of the faults put on purpose in the code."
            this.report.from(putFaults)
            this.classes.from(classes)
            sources.from(main.allKotlinSourceSets.map { it.kotlin.sourceDirectories })
            root.set(rootDir)
        }
    }
}
