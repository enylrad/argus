package es.enylrad.argus.quality

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DocumentsTest {
    @Test
    fun everyLinkLeadsSomewhere() = assertNoProblems(brokenLinks(thisRepository))

    @Test
    fun everyDecisionIsCompleteAndInTheTable() = assertNoProblems(incompleteDecisions(thisRepository))

    @Test
    fun theGeneralRulesCanBeCopiedToAnotherRepository() =
        assertNoProblems(namesOfThisRepositoryInGeneralRules(thisRepository))

    /** If a folder changed its name, its rule would look at nothing and pass. */
    @Test
    fun theRulesHaveSomethingToLookAt() {
        for (path in listOf("README.md", "docs/adr/README.md", ".claude/rules/general/code.md")) {
            assertTrue(path in thisRepository.paths, "$path is not in the repository")
        }
        assertTrue(thisRepository.paths.any { it.startsWith("docs/adr/0001-") }, "there are no decisions")
    }

    @Test
    fun aLinkToAMissingFileIsBroken() {
        val repository = madeUpRepository(
            "README.md" to "[Design](docs/design/README.md) and [guide](docs/Guide.md)",
            "docs/guide.md" to "<img src=\"phone.png\"> and [back](../README.md)",
        )

        val expected = listOf(
            "README.md: the link to docs/design/README.md leads nowhere",
            // The case of the letters counts on GitHub.
            "README.md: the link to docs/Guide.md leads nowhere",
            "docs/guide.md: the link to phone.png leads nowhere",
        )
        assertEquals(expected, brokenLinks(repository))
    }

    @Test
    fun aLinkToAMissingHeadingIsBroken() {
        val readme = """
            # Argus
            [Up](#argus) [down](#the-end) [steps](docs/guide.md#step-3)
        """.trimIndent()
        val guide = """
            # Guide
            ```shell
            # Step 3
            ```
        """.trimIndent()

        val expected = listOf(
            "README.md: the link to #the-end leads nowhere",
            // The one inside the block of code is not a heading.
            "README.md: the link to docs/guide.md#step-3 leads nowhere",
        )
        assertEquals(expected, brokenLinks(madeUpRepository("README.md" to readme, "docs/guide.md" to guide)))
    }

    @Test
    fun headingsAreFoundByTheNameGitHubGivesThem() {
        val text = """
            # What it does (not) do?
            ## The `cli`: apps & tools
            ## Año_1
            ## See [the plan](plan.md)
            ## See the plan ##
            [1](#what-it-does-not-do) [2](#the-cli-apps--tools) [3](#año_1) [4](#see-the-plan) [5](#see-the-plan-1)
        """.trimIndent()

        assertEquals(emptyList(), brokenLinks(madeUpRepository("README.md" to text, "plan.md" to "")))
    }

    @Test
    fun whatIsNotALinkToTheRepositoryIsLeftAlone() {
        val text = """
            [Web](https://example.org/missing.md) [mail](mailto:a@example.org) [folder](docs) [line](docs/a.kt#L3)
            `[inline](missing.md)` <!-- [comment](missing.md) -->
            ```markdown
            [block](missing.md)
            ```
        """.trimIndent()

        assertEquals(emptyList(), brokenLinks(madeUpRepository("README.md" to text, "docs/a.kt" to "")))
    }

    @Test
    fun aCompleteDecisionHasNoProblems() =
        assertEquals(emptyList(), incompleteDecisions(madeUpRepository(DECISION to COMPLETE, TABLE to ROW)))

    @Test
    fun aDecisionWithoutASectionIsIncomplete() {
        val incomplete = COMPLETE.replace("## Discarded alternatives\n", "")

        val expected =
            listOf("$DECISION: its sections are not Context, Decision, Discarded alternatives, Consequences")
        assertEquals(expected, incompleteDecisions(madeUpRepository(DECISION to incomplete, TABLE to ROW)))
    }

    @Test
    fun theTableSaysTheSameAsTheDecision() {
        val superseded = COMPLETE.replace("accepted", "superseded by 0002")

        val expected =
            listOf(
                "$DECISION: $TABLE does not have this row: | [0001](0001-cable.md) | By cable | Superseded by 0002 |",
            )
        assertEquals(expected, incompleteDecisions(madeUpRepository(DECISION to superseded, TABLE to ROW)))
    }

    @Test
    fun aDecisionSaysItsNumberItsTitleAndItsStatus() {
        val wrong = COMPLETE.replace("# 0001.", "# 0002.").replace("accepted", "maybe")

        val expected = listOf(
            "$DECISION: its first line is not \"# 0001. Title\"",
            "$DECISION: it does not say \"Date: YYYY-MM-DD · Status: accepted\", or superseded by which",
        )
        assertEquals(expected, incompleteDecisions(madeUpRepository(DECISION to wrong, TABLE to ROW)))
    }

    @Test
    fun aDecisionHasItsOwnNumber() {
        val copy = "docs/adr/0001-wifi.md"
        val rows = "$ROW\n| [0001](0001-wifi.md) | By cable | Accepted |"
        val unnumbered = "docs/adr/wifi.md"
        val files = arrayOf(DECISION to COMPLETE, copy to COMPLETE, unnumbered to COMPLETE, TABLE to rows)

        val expected = listOf(
            "0001 is the number of several decisions: $DECISION, $copy",
            "$unnumbered: its name is not like 0001-what-was-decided.md",
        )
        assertEquals(expected, incompleteDecisions(madeUpRepository(*files)))
    }

    @Test
    fun aGeneralRuleDoesNotNameThisRepository() {
        val rules = ".claude/rules/general/code.md"
        val repository = madeUpRepository(
            rules to "Colors live in core/designsystem, never in an interface of Kotlin.",
            "CLAUDE.md" to "Argus watches a face.",
        )

        val expected =
            listOf("$rules: \"core/\" belongs to this repository", "$rules: \"Kotlin\" belongs to this repository")
        assertEquals(expected, namesOfThisRepositoryInGeneralRules(repository))
    }

    private companion object {
        const val DECISION = "docs/adr/0001-cable.md"
        const val TABLE = "docs/adr/README.md"
        const val ROW = "| [0001](0001-cable.md) | By cable | Accepted |"
        val COMPLETE = """
            # 0001. By cable

            Date: 2026-12-18 · Status: accepted

            ## Context
            ## Decision
            ## Discarded alternatives
            ## Consequences
        """.trimIndent()
    }
}
