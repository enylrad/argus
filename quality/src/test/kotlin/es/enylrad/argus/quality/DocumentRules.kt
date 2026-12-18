package es.enylrad.argus.quality

import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString

private const val DECISIONS = "docs/adr/"
private const val TABLE_OF_DECISIONS = "docs/adr/README.md"
private const val GENERAL_RULES = ".claude/rules/general/"

private val CodeBlock = Regex("""^ {0,3}(```+|~~~+)[\s\S]*?^ {0,3}\1""", RegexOption.MULTILINE)
private val InlineCode = Regex("`[^`\n]*`")
private val HtmlComment = Regex("<!--[\\s\\S]*?-->")
private val Link = Regex("""]\(([^)\s]+)[^)]*\)|\b(?:src|href)="([^"]+)"""")
private val Scheme = Regex("^[a-z][a-z0-9+.-]*:", RegexOption.IGNORE_CASE)

private val Heading = Regex("^#{1,6} +(.+?)[ #]*$", RegexOption.MULTILINE)
private val LinkInHeading = Regex("""\[([^]]*)]\([^)]*\)""")
private val NotInAnchor = Regex("""[^\p{L}\p{M}\p{N}\p{Pc} -]""")

private val DecisionFile = Regex("""(\d{4})-[a-z0-9-]+\.md""")
private val DecisionTitle = Regex("""# (\d{4})\. (.+)""")
private val DecisionStatus = Regex("""Date: \d{4}-\d{2}-\d{2} · Status: (accepted|superseded by \d{4})""")
private val DecisionSections = listOf("Context", "Decision", "Discarded alternatives", "Consequences")
private val Section = Regex("^## (.+)$", RegexOption.MULTILINE)

/** The name of this project, its folders, its subject and its tools: none means anything in another repository. */
private val OfThisRepository = Regex(
    """argus|enylrad|\b(androidApp|panelApp|shared|core|feature|quality|build-logic|tooling)/|""" +
        """\b(face|camera|panel|drowsiness|phone)\b|""" +
        """\b(kotlin|java|android|ios|gradle|compose|konsist|ktlint|detekt|kover|mediapipe|camerax|ktor|metro)\b""",
    RegexOption.IGNORE_CASE,
)

private fun Repository.documents() = paths.filter { it.endsWith(".md") }

private fun String.withoutCodeBlocks() = replace(CodeBlock, "").replace(HtmlComment, "")

/** Links and images that lead to a file or a heading that is not there. The ones to the Internet are not tried. */
fun brokenLinks(repository: Repository): List<String> = repository.documents().flatMap { document ->
    Link.findAll(repository.read(document).withoutCodeBlocks().replace(InlineCode, ""))
        .map { link -> link.groupValues.drop(1).first(String::isNotEmpty) }
        .filterNot(Scheme::containsMatchIn)
        .filterNot { target -> repository.hasTarget(document, target) }
        .map { target -> "$document: the link to $target leads nowhere" }
}

private fun Repository.hasTarget(document: String, target: String): Boolean {
    val file = target.substringBefore('#')
    val anchor = target.substringAfter('#', missingDelimiterValue = "")
    val path = if (file.isEmpty()) {
        document
    } else {
        Path.of(document).resolveSibling(file).normalize().invariantSeparatorsPathString
    }
    // Compared with what git lists and not with the disk: Windows finds README.md as readme.md, and GitHub does not.
    val exists = path in paths || paths.any { it.startsWith("$path/") }
    return exists && (anchor.isEmpty() || !path.endsWith(".md") || anchor in anchorsOf(read(path)))
}

/** The anchor GitHub gives to each heading: a repeated one gets a number behind. */
private fun anchorsOf(document: String): Set<String> {
    val timesSeen = mutableMapOf<String, Int>()
    return Heading.findAll(document.withoutCodeBlocks()).mapTo(mutableSetOf()) { heading ->
        val text = heading.groupValues[1].replace(LinkInHeading, "$1")
        val anchor = text.lowercase().replace(NotInAnchor, "").replace(' ', '-')
        val repeated = timesSeen.merge(anchor, 1, Int::plus)!! - 1
        if (repeated == 0) anchor else "$anchor-$repeated"
    }
}

/** Decisions that do not follow the template of `docs/adr/README.md` or that its table does not list as they are. */
fun incompleteDecisions(repository: Repository): List<String> {
    val files = repository.paths.filter { it.startsWith(DECISIONS) && it != TABLE_OF_DECISIONS }
    val repeated = files.groupBy { it.removePrefix(DECISIONS).substringBefore('-') }
        .filterValues { it.size > 1 }
        .map { (number, sameNumber) -> "$number is the number of several decisions: ${sameNumber.joinToString()}" }
    return repeated + files.flatMap { path -> decisionProblems(repository, path).map { "$path: $it" } }
}

private fun decisionProblems(repository: Repository, path: String): List<String> {
    val file = path.removePrefix(DECISIONS)
    val number = DecisionFile.matchEntire(file)?.groupValues?.get(1)
        ?: return listOf("its name is not like 0001-what-was-decided.md")
    val lines = repository.read(path).lines()
    val title = DecisionTitle.matchEntire(lines.first())?.takeIf { it.groupValues[1] == number }?.groupValues?.get(2)
    val status = lines.firstNotNullOfOrNull(DecisionStatus::matchEntire)?.groupValues?.get(1)
    val sections = Section.findAll(lines.joinToString("\n").withoutCodeBlocks()).map { it.groupValues[1] }.toList()
    val row = "| [$number]($file) | $title | ${status?.replaceFirstChar(Char::uppercase)} |"
    return buildList {
        if (title == null) add("its first line is not \"# $number. Title\"")
        if (status == null) add("it does not say \"Date: YYYY-MM-DD · Status: accepted\", or superseded by which")
        if (sections != DecisionSections) add("its sections are not ${DecisionSections.joinToString()}")
        if (title != null && status != null && row !in repository.read(TABLE_OF_DECISIONS).lines()) {
            add("$TABLE_OF_DECISIONS does not have this row: $row")
        }
    }
}

/** What stops the general rules from being copied to another repository as they are. */
fun namesOfThisRepositoryInGeneralRules(repository: Repository): List<String> =
    repository.paths.filter { it.startsWith(GENERAL_RULES) }.flatMap { path ->
        OfThisRepository.findAll(repository.read(path))
            .map { name -> "$path: \"${name.value}\" belongs to this repository" }
    }
