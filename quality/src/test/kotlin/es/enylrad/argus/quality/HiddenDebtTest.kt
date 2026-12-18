package es.enylrad.argus.quality

import kotlin.test.Test
import kotlin.test.assertEquals

class HiddenDebtTest {
    @Test
    fun theRepositoryHidesNoDebt() = assertNoProblems(hiddenDebt(thisRepository))

    @Test
    fun aPendingNoteIsDebt() {
        val found = hiddenDebt(
            madeUpRepository(
                "shared/src/commonMain/kotlin/A.kt" to "val a = 1\n// TODO later",
                "androidApp/src/main/AndroidManifest.xml" to "<!-- FIXME -->",
                ".githooks/pre-push" to "# HACK",
                "docs/guide.md" to "Never write TODO in the code.",
            ),
        )

        val whatToDo = "what is put off goes to the accepted debt of the roadmap"
        val expected = listOf(
            "shared/src/commonMain/kotlin/A.kt:2: TODO: $whatToDo",
            "androidApp/src/main/AndroidManifest.xml:1: FIXME: $whatToDo",
            ".githooks/pre-push:1: HACK: $whatToDo",
        )
        assertEquals(expected, found)
    }

    @Test
    fun aCheckIsNotSilencedWithoutAReason() {
        val silenced = mapOf(
            "A.kt" to lines("/** What it is for. */", "@Suppress(\"MagicNumber\")"),
            "B.kt" to "@file:Suppress(\"MagicNumber\")",
            "C.kt" to lines("// Too far.", "", "@SuppressLint(\"NewApi\")"),
            "D.kt" to "//noinspection NewApi",
            "a.xml" to lines("<a", "tools:ignore=\"MissingClass\" />"),
            "a.ts" to "// @ts-expect-error",
            "a.sh" to "# shellcheck disable=SC2034",
            "build.gradle.kts" to "lint { disable += \"NewApi\" }",
            "a/build.gradle.kts" to "lint { informational += \"NewApi\" }",
            "b/build.gradle.kts" to "lint { abortOnError = false }",
            "d/build.gradle.kts" to "compilerOptions { allWarningsAsErrors.set(false) }",
            "c/build.gradle.kts" to "ktlint { ignoreFailures.set(true) }",
            "config/detekt/detekt.yml" to "MagicNumber:\n  active: false",
            "b.yml" to "ignoreAnnotated: ['Composable']",
            ".editorconfig" to "ktlint_standard_indent = disabled",
            ".github/workflows/ci.yml" to "continue-on-error: true",
        )

        for ((path, text) in silenced) {
            assertEquals(1, hiddenDebt(madeUpRepository(path to text)).size, "$path hides a check: $text")
        }
    }

    @Test
    fun aReasonBehindOrJustAboveIsEnough() {
        val explained = mapOf(
            "A.kt" to lines("// The drawing has 478 points.", "@Suppress(\"MagicNumber\")"),
            "B.kt" to "@Suppress(\"MagicNumber\") // The drawing has 478 points.",
            "a.xml" to lines("<!-- Only the test build has it. -->", "<a", "tools:ignore=\"MissingClass\" />"),
            "a.ts" to "// @ts-expect-error the types of the library miss this option",
            "detekt.yml" to "# A property is the name of its number.\nignorePropertyDeclaration: true",
            "other.yml" to "ignoreNamedArgument: false",
        )

        for ((path, text) in explained) {
            assertEquals(emptyList(), hiddenDebt(madeUpRepository(path to text)), path)
        }
    }

    @Test
    fun aSilencedCheckIsNotTheReasonOfTheNext() {
        val twice = lines("// It has to be old.", "//noinspection NewApi", "//noinspection Deprecated")

        val expected = listOf("A.kt:3: noinspection: say why in a comment, behind it or just above")
        assertEquals(expected, hiddenDebt(madeUpRepository("A.kt" to twice)))
    }

    @Test
    fun aBaselineIsDebt() {
        val expected = listOf("config/detekt/baseline.xml: a baseline hides warnings: fix them")
        assertEquals(expected, hiddenDebt(madeUpRepository("config/detekt/baseline.xml" to "<a />")))
    }

    @Test
    fun aTestThatDoesNotRunIsDebt() {
        val skipped = mapOf(
            "ATest.kt" to "@Ignore",
            "BTest.kt" to "@Disabled(\"it fails\")",
            "a.test.ts" to "test.skip('it fails')",
            "b.test.ts" to "test.only('this one')",
            "c.test.ts" to "test('it fails', { skip: true })",
        )
        for ((path, text) in skipped) {
            assertEquals(1, hiddenDebt(madeUpRepository(path to text)).size, "$path does not run: $text")
        }

        val running = arrayOf(
            "A.kt" to "@IgnoredOnParcel val a = bytes.skip(1)",
            "a.test.ts" to "test('a', { skip: false })",
        )
        assertEquals(emptyList(), hiddenDebt(madeUpRepository(*running)))
    }

    private fun lines(vararg lines: String) = lines.joinToString("\n")
}
