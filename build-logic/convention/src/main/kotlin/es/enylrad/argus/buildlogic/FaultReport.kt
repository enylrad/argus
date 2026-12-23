package es.enylrad.argus.buildlogic

import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

private const val UNIT = "Lkotlin/Unit;"

/** What PIT says of a code that is not in any line. */
private const val NO_LINE = 0

/** The first line of the comment that skips the faults of the line below it, with its reason. */
private val SkippedFaults = Regex("""// (\d+) faults? nobody could notice: \S.*""")

/** A line of the code. The [file] goes with its package: `es/enylrad/argus/core/vision/Eyes.kt`. */
internal data class SourceLine(val file: String, val line: Int)

/** A fault put on purpose: one [change] in a line. */
internal data class Fault(val place: SourceLine, val change: String, val isNoticed: Boolean)

/**
 * The faults in a [report] of PIT that mean something. These do not, because nobody could write them:
 *
 * - That of a getter, or of the `Unit` that a lambda returns. Kotlin writes both by itself.
 * - That of what stops a coroutine and goes on with it, which Kotlin writes too. Some of it is in no line.
 * - That of a file that is not [written] here: an object that a library puts in the place where it is called.
 * - That of an inline function, when nobody runs it. Its copies are run, and they have the same faults.
 *
 * Those of a composable are left out too, because a screen has no figure to reach.
 */
internal fun faultsIn(report: String, code: CompiledCode, written: Set<String>): List<Fault> {
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report.byteInputStream())
    val mutations = document.getElementsByTagName("mutation")
    return List(mutations.length) { i -> mutations.item(i) as Element }.mapNotNull { mutation ->
        val className = mutation.text("mutatedClass")
        val name = mutation.text("mutatedMethod")
        val descriptor = mutation.text("methodDescription")
        val method = "$className.$name$descriptor"
        val file = className.substringBeforeLast('.').replace('.', '/') + "/" + mutation.text("sourceFile")
        val change = mutation.text("description")
        val line = mutation.text("lineNumber").toInt()
        val meansNothing = file !in written ||
            line == NO_LINE ||
            code.isGetter(method) ||
            code.isCoroutineStep(method, mutation.text("index").toInt()) ||
            code.isInComposable("$className.$name") ||
            (code.isInline(method) && mutation.getAttribute("status") == "NO_COVERAGE") ||
            (descriptor.endsWith(UNIT) && change.startsWith("replaced return value"))
        if (meansNothing) return@mapNotNull null
        Fault(
            place = SourceLine(file, code.lineInFile(className, line)),
            // That of a return says again, at length, where it is.
            change = "${change.substringBefore(" for ")}, in $name",
            isNoticed = mutation.getAttribute("detected") == "true",
        )
    }
}

private fun Element.text(tag: String): String = getElementsByTagName(tag).item(0).textContent

/** How many faults nobody could notice in each line of a [file], as the comment above it says. */
internal fun skippedIn(file: String, lines: List<String>): List<Pair<SourceLine, Int>> =
    lines.mapIndexedNotNull { i, line ->
        val (count) = SkippedFaults.matchEntire(line.trim())?.destructured ?: return@mapIndexedNotNull null
        val comment = lines.drop(i).takeWhile { it.trim().startsWith("//") }
        SourceLine(file, i + comment.size + 1) to count.toInt()
    }

/**
 * What the tests notice of some [faults], without the [skipped] ones. A comment skips as many as it says: if its line
 * has one more, a test became worse, so it skips none.
 */
internal class Verdict(faults: List<Fault>, skipped: Map<SourceLine, Int>) {
    private val missed = faults.filterNot { it.isNoticed }.groupBy { it.place }

    val wrongComments = skipped.filter { (place, count) -> missed[place].orEmpty().size != count }.keys
    val unnoticed = (missed - (skipped.keys - wrongComments)).values.flatten()
    val noticed = faults.count { it.isNoticed }
    val counted = noticed + unnoticed.size
}
