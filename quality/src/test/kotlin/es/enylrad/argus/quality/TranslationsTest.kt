package es.enylrad.argus.quality

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranslationsTest {
    @Test
    fun everySharedTextIsTranslated() = assertNoProblems(missingTranslations(thisRepository))

    /** If the Compose resources folder moved, the rule would see nothing and pass. */
    @Test
    fun theRuleHasStringsToLookAt() {
        assertTrue(
            "shared/src/commonMain/composeResources/values/strings.xml" in thisRepository.paths,
            "shared composeResources strings are missing",
        )
    }

    @Test
    fun matchingTranslationsPass() {
        val en = resources(
            """<string name="app_name" translatable="false">Argus</string>""",
            """<string name="summary">%1${'$'}s: %2${'$'}.1f ms (%3${'$'}d%%)</string>""",
        )
        val es = resources(
            """<string name="summary">%2${'$'}.1f ms (%3${'$'}d%%) para %1${'$'}s</string>""",
        )

        assertEquals(emptyList(), missingTranslations(madeUpRepository(EN to en, ES to es)))
    }

    @Test
    fun aMissingLocaleFileIsFound() {
        val en = resources("""<string name="title">About</string>""")

        assertEquals(listOf("$EN: missing $ES"), missingTranslations(madeUpRepository(EN to en)))
    }

    @Test
    fun missingAndExtraKeysAreFound() {
        val en = resources(
            """<string name="about">About</string>""",
            """<string name="version">Version</string>""",
        )
        val es = resources(
            """<string name="about">Acerca de</string>""",
            """<string name="old">Antiguo</string>""",
        )

        val expected = listOf(
            "$ES: missing translation for \"version\"",
            "$ES: \"old\" does not exist in $EN",
        )
        assertEquals(expected, missingTranslations(madeUpRepository(EN to en, ES to es)))
    }

    @Test
    fun pluralsAndListsAreTranslatedToo() {
        val blinks = """<plurals name="blinks"><item quantity="other">%1${'$'}d blinks</item></plurals>"""
        val views = """<string-array name="views"><item>Sleep</item></string-array>"""

        val expected = listOf(
            "$ES: missing translation for \"plurals blinks\"",
            "$ES: missing translation for \"string-array views\"",
        )
        val found = missingTranslations(madeUpRepository(EN to resources(blinks, views), ES to resources()))
        assertEquals(expected, found)
    }

    /** Spanish has a quantity for millions that English lacks. */
    @Test
    fun aPluralMayHaveOtherQuantities() {
        val en = resources("""<plurals name="blinks"><item quantity="other">%1${'$'}d blinks</item></plurals>""")
        val es = resources(
            """
                <plurals name="blinks">
                    <item quantity="many">%1${'$'}d de parpadeos</item>
                    <item quantity="other">%1${'$'}d parpadeos</item>
                </plurals>
            """.trimIndent(),
        )

        assertEquals(emptyList(), missingTranslations(madeUpRepository(EN to en, ES to es)))
    }

    @Test
    fun mismatchedPlaceholdersAreFound() {
        val en = resources("""<string name="age">Around %1${'$'}d years</string>""")
        val es = resources("""<string name="age">Alrededor de %1${'$'}s años</string>""")

        val expected = listOf("$ES: \"age\" does not match the format placeholders of $EN")
        assertEquals(expected, missingTranslations(madeUpRepository(EN to en, ES to es)))
    }

    @Test
    fun anOrphanLocaleFileIsFound() {
        val es = resources("""<string name="about">Acerca de</string>""")

        assertEquals(listOf("$ES: has no matching $EN"), missingTranslations(madeUpRepository(ES to es)))
    }

    private companion object {
        const val EN = "feature/settings/src/commonMain/composeResources/values/strings.xml"
        const val ES = "feature/settings/src/commonMain/composeResources/values-es/strings.xml"

        fun resources(vararg entries: String) =
            entries.joinToString(separator = "\n", prefix = "<resources>\n", postfix = "\n</resources>")
    }
}
