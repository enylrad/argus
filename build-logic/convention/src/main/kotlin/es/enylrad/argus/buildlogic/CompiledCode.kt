package es.enylrad.argus.buildlogic

import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.AbstractInsnNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodNode
import java.io.File

private const val COMPOSABLE = "Landroidx/compose/runtime/Composable;"

/** What a getter does, in a class and in an object, before it returns. */
private val StepsOfGetters = setOf(listOf(Opcodes.ALOAD, Opcodes.GETFIELD), listOf(Opcodes.GETSTATIC))

/** `38#1:88,3`: what the line 38 calls was copied to the 3 lines that start at the 88. A single one has no `,1`. */
private val Copy = Regex("""(\d+)#\d+:(\d+)(?:,(\d+))?""")

/** What the [classes] of a module say of how Kotlin compiled it. */
internal class CompiledCode(classes: Iterable<File>) {
    private val callers = mutableMapOf<String, Map<Int, Int>>()
    private val getters = mutableSetOf<String>()
    private val inlineFunctions = mutableSetOf<String>()
    private val composables = mutableSetOf<String>()

    init {
        for (file in classes.filter { it.extension == "class" }) {
            val code = ClassNode().also { ClassReader(file.readBytes()).accept(it, ClassReader.SKIP_FRAMES) }
            val className = code.name.replace('/', '.')
            fun namesOf(methods: List<MethodNode>) = methods.map { "$className.${it.name}${it.desc}" }
            callers[className] = callersIn(code.sourceDebug.orEmpty())
            getters += namesOf(code.methods.filter { it.isGetter() })
            inlineFunctions += namesOf(code.methods.filter { it.isInline() })
            composables += code.methods.filter { it.isComposable() }.map { "$className.${it.name}" }
        }
    }

    /**
     * The line of the file for one that a class says. The code of an inline function is copied where it is called, with
     * lines that go after the end of the file.
     */
    fun lineInFile(className: String, line: Int): Int = callers[className]?.get(line) ?: line

    /** Whether a method, such as `es.enylrad.Head.getTurn()F`, only gives what a property keeps. */
    fun isGetter(method: String): Boolean = method in getters

    /** Whether a method is an inline function as it was written, which nobody runs: only its copies are. */
    fun isInline(method: String): Boolean = method in inlineFunctions

    /** Whether a method is a composable or something inside one, such as the lambda of a button. */
    fun isInComposable(method: String): Boolean = composables.any { method.named().startsWith(it.named()) }

    /** `HomeKt.HomeScreen` has inside both `HomeKt.HomeScreen$lambda$0` and `HomeKt$HomeScreen$1.invoke`. */
    private fun String.named() = replace('.', '$').replace('-', '_') + '$'
}

private fun MethodNode.isGetter(): Boolean =
    instructions.map(AbstractInsnNode::getOpcode).filter { it >= 0 }.dropLast(1) in StepsOfGetters

/** Kotlin leaves a variable with this name in an inline function and in each of its copies. */
private fun MethodNode.isInline(): Boolean = localVariables.orEmpty().any { it.name == "\$i\$f\$$name" }

private fun MethodNode.isComposable(): Boolean = invisibleAnnotations.orEmpty().any { it.desc == COMPOSABLE }

/** For each line that was copied into a class, the one that calls it. The [debug] of the class says it (JSR 45). */
internal fun callersIn(debug: String): Map<Int, Int> =
    Copy.findAll(debug.substringAfter("*S KotlinDebug", "")).map { it.destructured }.flatMap { (caller, first, count) ->
        List(count.toIntOrNull() ?: 1) { i -> first.toInt() + i to caller.toInt() }
    }.toMap()
