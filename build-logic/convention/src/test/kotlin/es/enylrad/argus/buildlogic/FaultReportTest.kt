package es.enylrad.argus.buildlogic

import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes.ARETURN
import org.objectweb.asm.Opcodes.IF_ACMPNE
import org.objectweb.asm.Opcodes.INVOKESTATIC
import org.objectweb.asm.tree.ClassNode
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

    suspend fun waitsOnce(step: suspend () -> Unit) = step()

    suspend fun waitsTwice(step: suspend () -> Unit) {
        step()
        step()
    }

    suspend fun adds(step: suspend () -> Int) = step() + step()
}

private val SampleClasses = File(Sample::class.java.protectionDomain.codeSource.location.toURI())
private val SampleCode by lazy { CompiledCode(SampleClasses.walk().asIterable()) }

class FaultReportTest {
    @Test
    fun aFaultThatNobodyCouldWriteDoesNotCount() {
        assertEquals(null, changeIn("getKept", NEGATED))
        assertEquals(null, changeIn("inlined", NEGATED, OF_INLINED, status = "NO_COVERAGE"))
        assertEquals(null, changeIn("caller", NEGATED, file = "Comparisons.kt"))
        assertEquals(null, changeIn("caller", "$NOTHING_RETURNED for a/b::c", OF_UNIT))
        assertEquals(null, changeIn("caller", NEGATED, line = 0))
    }

    @Test
    fun whatStopsACoroutineAndGoesOnWithItDoesNotCount() {
        val throwsFailure = listOf(INVOKESTATIC)
        val stops = listOf(IF_ACMPNE, ARETURN)
        val returnsUnit = listOf(ARETURN)
        val waitsTwice = throwsFailure + stops + throwsFailure + stops + throwsFailure

        assertEquals(stops + returnsUnit, leftOutIn("waitsOnce"))
        assertEquals(waitsTwice + returnsUnit, leftOutIn("waitsTwice"))
        assertEquals(waitsTwice, leftOutIn("adds"), "what it returns counts")
        assertEquals(emptyList(), leftOutIn("getCalculated"))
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

    /** The instructions of a method of [Sample] whose faults do not count, in their order. */
    private fun leftOutIn(method: String): List<Int> {
        val code = ClassNode().also { ClassReader(Sample::class.java.name).accept(it, 0) }
        val written = code.methods.single { it.name == method }
        return written.instructions.map { it.opcode }.filterIndexed { i, opcode ->
            opcode >= 0 && changeIn(method, NEGATED, written.desc, place = i + 1) == null
        }
    }

    private fun fault(line: Int, isNoticed: Boolean = false) = Fault(SourceLine(FILE, line), NEGATED, isNoticed)

    /** What is said of a fault in a method of [Sample], or null when it does not count. */
    private fun changeIn(
        method: String,
        change: String,
        descriptor: String = OF_CALLER,
        status: String = "SURVIVED",
        file: String = "FaultReportTest.kt",
        line: Int = 1,
        place: Int = 1,
    ): String? {
        val report = "<mutations><mutation detected='false' status='$status'><sourceFile>$file</sourceFile>" +
            "<mutatedClass>$PACKAGE.Sample</mutatedClass><mutatedMethod>$method</mutatedMethod>" +
            "<methodDescription>$descriptor</methodDescription><lineNumber>$line</lineNumber>" +
            "<indexes><index>$place</index></indexes>" +
            "<description>$change</description></mutation></mutations>"
        return faultsIn(report, SampleCode, setOf(FILE)).singleOrNull()?.change
    }
}
