package es.enylrad.argus.quality

import kotlin.test.Test
import kotlin.test.assertEquals

class RawStyleTest {
    @Test
    fun colorsAndMeasuresLiveInTheDesignSystem() = assertNoProblems(rawStyle(thisRepository, AcceptedRawStyle))

    @Test
    fun theAcceptedDebtSaysWhyAndUntilWhen() = assertNoProblems(incompleteAcceptedDebt(thisRepository))

    @Test
    fun aRawValueIsFoundOutsideTheDesignSystem() {
        val raw = listOf(
            "Color(0xFF04342C)",
            "Color(red = 4, green = 52, blue = 44)",
            "Color.White",
            "Color.Companion.DarkGray",
            "android.graphics.Color.LTGRAY or Color.RED",
            "Color.parseColor(text)",
            "parse(\"#04342C\")",
            "Modifier.padding(12.dp)",
            "Modifier.padding(0.5.dp)",
            "1.5f.sp",
            "0.sp",
            "Dp(8f)",
        )
        for (code in raw) {
            assertEquals(1, rawStyle(withCode(code), accepted = emptyMap()).size, code)
        }
    }

    @Test
    fun aNameIsNotARawValue() {
        val named = """
            /** As in `val IrisRadius = 6.dp`. */
            Color(packed) // Color.White
            Color.Transparent
            PaddingValues(0.dp)
            size.dp
            Spacing.medium
        """.trimIndent()

        assertEquals(emptyList(), rawStyle(withCode(named), accepted = emptyMap()))
    }

    @Test
    fun previewsMayUseLocalCanvasMeasuresWithoutHidingRealCode() {
        val code = """
            @PreviewLightDark
            @Composable
            private fun CardPreview() {
                Box(Modifier.size(360.dp)) {
                    Card()
                }
            }

            @Composable
            fun Card() {
                Box(Modifier.padding(12.dp))
            }
        """.trimIndent()

        val expected = listOf("$CODE:11: 12.dp: name it in core/designsystem and use its name")
        assertEquals(expected, rawStyle(withCode(code), accepted = emptyMap()))
    }

    @Test
    fun rawValuesHaveAHome() {
        val repository = madeUpRepository(
            ROADMAP to "",
            "core/designsystem/src/commonMain/kotlin/Colors.kt" to "val Awake = Color(0xFF04342C)",
            "androidApp/src/main/res/values/colors.xml" to "<color name=\"icon\">#04342C</color>",
            "androidApp/src/main/res/values/themes.xml" to "<!-- #000 -->\n<item>#04342C</item>",
            "shared/src/jvmTest/kotlin/ATest.kt" to "assertHeightIsEqualTo(48.dp)",
        )

        val expected =
            listOf(
                "androidApp/src/main/res/values/themes.xml:2: #04342C: name it in core/designsystem and use its name",
            )
        assertEquals(expected, rawStyle(repository, accepted = emptyMap()))
    }

    @Test
    fun theDrawnFaceHasColorsOfItsOwnButNoMeasures() {
        val code = "val Skin = Color(0xFFD9A88A)\nval Width = 12.dp"
        val repository = madeUpRepository(
            ROADMAP to "",
            "core/testing/src/commonMain/kotlin/A.kt" to code,
            "core/session/src/commonMain/kotlin/A.kt" to code,
        )

        val found = rawStyle(repository, accepted = emptyMap()).map { it.substringBefore(": name it") }
        val expected = listOf(
            "core/testing/src/commonMain/kotlin/A.kt:2: 12.dp",
            "core/session/src/commonMain/kotlin/A.kt:1: Color(0x",
            "core/session/src/commonMain/kotlin/A.kt:2: 12.dp",
        )
        assertEquals(expected, found)
    }

    @Test
    fun acceptedDebtIsAllowedWhileTheRoadmapSaysSo() {
        val accepted = mapOf(CODE to "Colors in shared")

        assertEquals(emptyList(), rawStyle(withCode("Color.White", ENTRY), accepted))
        assertEquals(
            listOf("$CODE: docs/ROADMAP.md does not accept \"Colors in shared\""),
            rawStyle(withCode("Color.White"), accepted),
        )
        assertEquals(
            listOf("$CODE: it has no raw style any more: stop accepting it"),
            rawStyle(withCode("Palette.white", ENTRY), accepted),
        )
    }

    @Test
    fun anEntryOfTheDebtIsComplete() {
        val undated = ENTRY.replace("2026-12-18", "soon")
        val unexplained = ENTRY.replace("No design system yet", "")

        assertEquals(emptyList(), incompleteAcceptedDebt(withCode("", ENTRY)))
        for (entry in listOf(undated, unexplained)) {
            val expected = "docs/ROADMAP.md: \"Colors in shared\" does not say what, why, since (YYYY-MM-DD) and until"
            assertEquals(listOf(expected), incompleteAcceptedDebt(withCode("", entry)))
        }
    }

    private companion object {
        const val ROADMAP = "docs/ROADMAP.md"
        const val CODE = "shared/src/commonMain/kotlin/A.kt"
        const val ENTRY = "| Colors in shared | No design system yet | 2026-12-18 | Phase 2 |"

        /** A repository with a file of code and a roadmap that accepts [debt]. */
        fun withCode(code: String, debt: String = ""): Repository {
            val table =
                listOf("## Accepted debt", "", "| What | Why | Since | Until |", "| --- | --- | --- | --- |", debt)
            return madeUpRepository(CODE to code, ROADMAP to table.joinToString("\n"))
        }
    }
}
