package es.enylrad.argus.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

private const val MIN_NOTICED_PERCENT = 80
private const val WHOLE_PERCENT = 100

/** Says which faults no test noticed, also with `--quiet`, which is how the git hooks call Gradle. */
abstract class FaultsCheck : DefaultTask() {
    @get:InputFiles
    abstract val report: ConfigurableFileCollection

    @get:InputFiles
    abstract val classes: ConfigurableFileCollection

    @get:InputFiles
    abstract val sources: ConfigurableFileCollection

    @get:Internal
    abstract val root: DirectoryProperty

    @TaskAction
    fun check() {
        // Without faults to put, PIT writes no report.
        val found = report.filter { it.exists() }.singleOrNull()?.readText()
        val files = buildMap { sources.asFileTree.visit { if (!isDirectory) put(path, file) } }
        val faults = found?.let { faultsIn(it, CompiledCode(classes.asFileTree), files.keys) }.orEmpty()
        val verdict = Verdict(faults, files.flatMap { (path, file) -> skippedIn(path, file.readLines()) }.toMap())

        fun say(place: SourceLine, problem: String) {
            val path = files.getValue(place.file).relativeTo(root.get().asFile).invariantSeparatorsPath
            logger.quiet("$path:${place.line}: $problem")
        }
        verdict.unnoticed.forEach { say(it.place, "no test notices this fault: ${it.change}") }
        verdict.wrongComments.forEach { say(it, "its comment does not say how many faults no test notices") }
        if (verdict.counted > 0) logger.quiet("$path: the tests notice ${verdict.noticed} of ${verdict.counted} faults")
        check(verdict.wrongComments.isEmpty()) {
            "A comment about faults that nobody could notice is not true any more."
        }
        check(verdict.noticed * WHOLE_PERCENT >= verdict.counted * MIN_NOTICED_PERCENT) {
            "The tests notice less than $MIN_NOTICED_PERCENT% of the faults. The others are above."
        }
    }
}
