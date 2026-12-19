package es.enylrad.argus.buildlogic

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

private const val PACKAGE = "es.enylrad.argus.buildlogic"
private const val FILE = "es/enylrad/argus/buildlogic/FaultReportTest.kt"
private const val NEGATED = "negated conditional"
private const val NOTHING_RETURNED = "replaced return value with null"

/** What a method takes and returns, in the classes. */
private const val OF_CALLER = "()I"
private const val OF_INLINED = "(Lkotlin/jvm/functions/Function0;)I"
private const val OF_UNIT = "()Lkotlin/Unit;"

/** The code that has the faults of these tests. */
private class Sample(val kept: Int) {
    val calculated get() = caller() + kept

    private fun caller() = inlined { kept }

    private inline fun inlined(number: () -> Int) = number() + 1
}

class FaultReportTest {
    @Test
    fun aFaultThatNobodyCouldWriteDoesNotCount() {
        assertEquals(null, changeIn("getKept", NEGATED))
        assertEquals(null, changeIn("inlined", NEGATED, OF_INLINED, status = "NO_COVERAGE"))
        assertEquals(null, changeIn("caller", NEGATED, file = "Comparisons.kt"))
        assertEquals(null, changeIn("caller", "$NOTHING_RETURNED for a/b::c", OF_UNIT))
    }

    @Test
    fun theOthersCount() {
        assertEquals("$NEGATED, in getCalculated", changeIn("getCalculated", NEGATED))
        assertEquals("$NEGATED, in inlined", changeIn("inlined", NEGATED, OF_INLINED))
        assertEquals("$NEGATED, in caller", changeIn("caller", NEGATED, OF_UNIT, status = "NO_COVERAGE"))
        assertEquals("$NOTHING_RETURNED, in caller", changeIn("caller", "$NOTHING_RETURNED for a/b::c"))
    }

    /** The line 38 calls a function whose 3 lines were copied to the 88, the 89 and the 90, and the 40, one of a line. */
    @Test
    fun aCopiedLineIsTheOneThatCallsIt() {
        val debug = "*S Kotlin\n*L\n1#1,87:1\n59#1,3:88\n*S KotlinDebug\n*L\n38#1:88,3\n40#1:91\n*E\n"

        assertEquals(mapOf(88 to 38, 89 to 38, 90 to 38, 91 to 40), callersIn(debug))
        assertEquals(emptyMap(), callersIn(""))
    }

    @Test
    fun aCommentSkipsTheFaultsOfTheLineBelowIt() {
        val lines = listOf("a()", "    // 2 faults nobody could notice: a reason", "    // in two lines.", "    b()")

        assertEquals(listOf(SourceLine(FILE, 4) to 2), skippedIn(FILE, lines))
        assertEquals(emptyList(), skippedIn(FILE, listOf("// 2 faults nobody could notice:", "b()")), "no reason")
    }

    @Test
    fun aCommentSkipsAsManyFaultsAsItSays() {
        val faults = listOf(fault(line = 1, isNoticed = true), fault(line = 4), fault(line = 4), fault(line = 5))
        val right = Verdict(faults, mapOf(SourceLine(FILE, 4) to 2))
        val wrong = Verdict(faults, mapOf(SourceLine(FILE, 4) to 1, SourceLine(FILE, 9) to 1))

        assertEquals(listOf(5), right.unnoticed.map { it.place.line })
        assertEquals(1 to 2, right.noticed to right.counted)
        assertEquals(emptySet(), right.wrongComments)
        assertEquals(listOf(4, 4, 5), wrong.unnoticed.map { it.place.line })
        assertEquals(1 to 4, wrong.noticed to wrong.counted)
        assertEquals(listOf(4, 9), wrong.wrongComments.map { it.line })
    }

    private fun fault(line: Int, isNoticed: Boolean = false) = Fault(SourceLine(FILE, line), NEGATED, isNoticed)

    /** What is said of a fault in a method of [Sample], or null when it does not count. */
    private fun changeIn(
        method: String,
        change: String,
        descriptor: String = OF_CALLER,
        status: String = "SURVIVED",
        file: String = "FaultReportTest.kt",
    ): String? {
        val classes = File(Sample::class.java.protectionDomain.codeSource.location.toURI())
        val report = "<mutations><mutation detected='false' status='$status'><sourceFile>$file</sourceFile>" +
            "<mutatedClass>$PACKAGE.Sample</mutatedClass><mutatedMethod>$method</mutatedMethod>" +
            "<methodDescription>$descriptor</methodDescription><lineNumber>1</lineNumber>" +
            "<description>$change</description></mutation></mutations>"
        return faultsIn(report, CompiledCode(classes.walk().asIterable()), setOf(FILE)).singleOrNull()?.change
    }
}
