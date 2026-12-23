package es.enylrad.argus.quality

private const val ROADMAP = "docs/ROADMAP.md"

/** Where a color or a measure gets its name. Android draws the icon and the first window before Compose starts. */
private val HomeOfStyle = Regex("""^core/designsystem/|^androidApp/src/main/res/values[^/]*/colors\.xml$""")

/** The drawn face stands in for what a camera sees, so its colors are not those of the app. Its measures are. */
private val HomeOfDrawing = Regex("^core/testing/")

/** Tests write the value they expect by hand, and Gradle draws nothing. */
private val DrawsNothing = Regex("""/src/\w*[tT]est/|^build-logic/|\.kts$""")

val KotlinComment = Regex("""/\*[\s\S]*?\*/|//.*""")
private val XmlComment = Regex("""<!--[\s\S]*?-->""")

private val RawColorInKotlin = listOf(
    """\bColor\( *(0x|\d|red\b)""",
    """\bColor\.(Companion\.)?(?i:black|white|(dark_?|light_?)?gray|red|green|blue|yellow|cyan|magenta)\b""",
    """\bColor\.(hsl|hsv|rgb|argb|parseColor)\b""",
    """"#[0-9a-fA-F]{6,8}"""",
).joinToString("|").toRegex()

private val RawMeasureInKotlin = listOf(
    """\b(?!0(?:\.0+)?f?\.dp\b)\d+(\.\d+)?f?\.(dp|sp|em)\b""",
    """\b(Dp|TextUnit)\( *\d""",
).joinToString("|").toRegex()

/** Preview functions live beside screens and may constrain their own preview canvas without polluting designsystem. */
private val PreviewHeader = Regex(
    """@Preview(?:LightDark)?\b(?:\([^)]*\))?(?:\s+(?:@\w+(?:\([^)]*\))?|private|internal|public))*\s+fun\b[^{=]*\{""",
)

private val RawInXml = Regex("""(?<!&)#[0-9a-fA-F]{3,8}\b""")

/** The files that break [rawStyle] for now, each with the entry of the accepted debt that says why and until when. */
val AcceptedRawStyle = emptyMap<String, String>()

/** Colors and measures without a name, outside the design system. [accepted] is the debt that still allows some. */
fun rawStyle(repository: Repository, accepted: Map<String, String>): List<String> {
    val found = repository.paths
        .filterNot { HomeOfStyle.containsMatchIn(it) || DrawsNothing.containsMatchIn(it) }
        .associateWith { path -> rawStyleIn(path, repository) }
        .filterValues(List<String>::isNotEmpty)
    val entries = acceptedDebt(repository).map(List<String>::first)
    return (found - accepted.keys).values.flatten() +
        (accepted - found.keys).map { (path, _) -> "$path: it has no raw style any more: stop accepting it" } +
        accepted.filterValues { it !in entries }.map { (path, entry) -> "$path: $ROADMAP does not accept \"$entry\"" }
}

private fun rawStyleIn(path: String, repository: Repository): List<String> {
    val (raw, comment) = when {
        path.endsWith(".xml") -> listOf(RawInXml) to XmlComment
        !path.endsWith(".kt") -> return emptyList()
        HomeOfDrawing.containsMatchIn(path) -> listOf(RawMeasureInKotlin) to KotlinComment
        else -> listOf(RawColorInKotlin, RawMeasureInKotlin) to KotlinComment
    }
    // What is left of a comment is its lines, so the ones below keep their number.
    val withoutComments = repository.read(path).replace(comment) { keepNewlines(it.value) }
    val code = if (path.endsWith(".kt")) withoutPreviews(withoutComments) else withoutComments
    val found = raw.asSequence().flatMap { it.findAll(code) }
    return found.problems(path, code, "name it in core/designsystem and use its name")
}

private fun keepNewlines(text: String): String = text.map { if (it == '\n') '\n' else ' ' }.joinToString("")

/** Blanks out `@Preview` / `@PreviewLightDark` bodies while preserving newlines so line numbers stay accurate. */
private fun withoutPreviews(code: String): String {
    val result = StringBuilder(code)
    var match = PreviewHeader.find(code)
    while (match != null) {
        val end = matchingClosingBrace(code, match.range.last)
        for (index in match.range.first..end) {
            if (result[index] != '\n') result[index] = ' '
        }
        match = if (end + 1 < code.length) PreviewHeader.find(code, startIndex = end + 1) else null
    }
    return result.toString()
}

private fun matchingClosingBrace(code: String, openBrace: Int): Int {
    var depth = 1
    var index = openBrace + 1
    while (index < code.length && depth > 0) {
        when (code[index]) {
            '{' -> depth++
            '}' -> depth--
        }
        index++
    }
    return index - 1
}

private const val DEBT_COLUMNS = 4
private const val SINCE_COLUMN = 2
private val IsoDate = Regex("""\d{4}-\d{2}-\d{2}""")

/** Entries of the accepted debt that do not say what is put off, why, since which day and until when. */
fun incompleteAcceptedDebt(repository: Repository): List<String> = acceptedDebt(repository)
    .filterNot { it.size == DEBT_COLUMNS && it.none(String::isEmpty) && IsoDate.matches(it[SINCE_COLUMN]) }
    .map { "$ROADMAP: \"${it.first()}\" does not say what, why, since (YYYY-MM-DD) and until" }

/** The cells of each row of the table at the end of the roadmap. */
private fun acceptedDebt(repository: Repository): List<List<String>> = repository.read(ROADMAP)
    .substringAfter("## Accepted debt\n", missingDelimiterValue = "")
    .lines()
    .filter { it.startsWith("|") }
    .drop(2) // The names of the columns and the line below them.
    .map { row -> row.trim().removeSurrounding("|").split("|").map(String::trim) }
