package es.enylrad.argus.quality

/** Text people read and scripts other tools generate: a word in them is not a note about the code. */
private val NotCode = Regex("""\.md$|^LICENSE$|^gradlew(\.bat)?$""")

/** These rules and their examples have to write down what they look for. */
private val TheseRules = Regex("""^quality/.*/HiddenDebt(Rules|Test)\.kt$""")

private val PendingNote = Regex("""\b(TODO|FIXME|HACK|XXX)\b""")
private val Baseline = Regex("""baseline[^/]*\.xml$""")
private val SkippedKotlinTest = Regex("""@(Ignore|Disabled)(On\w+|If\w*)?\b""")
private val SkippedNodeTest = Regex("""\.(skip|only|todo)\(|\b(skip|only|todo): *+(?!false)""")

/** Ways of hiding what a check says: in the code, in the configuration of the check, and in CI. */
private val SilencedCheck = listOf(
    """@(file:)?Suppress(Lint|Warnings)?\b""",
    """\bnoinspection\b""",
    """\btools:ignore=""",
    // TypeScript takes the reason in the same comment.
    """@ts-(ignore|nocheck|expect-error) *$""",
    """\bshellcheck disable=""",
    """\b(disable|informational) *\+=""",
    """\b(ignoreFailures|ignoreWarnings)\b.*true""",
    """\b(abortOnError|checkReleaseBuilds|warningsAsErrors|allWarningsAsErrors)\b.*false""",
    """\bactive: *false""",
    """\bignore\w*: *(?!false)\S""",
    """^ktlint_\S+ *= *disabled""",
    """\bcontinue-on-error: *true""",
).joinToString("|").toRegex(RegexOption.MULTILINE)

private val CommentBehind = Regex("""(//|#|<!--) *\w""")
private val CommentAbove = Regex("""(//|#) *\w.*|.*-->""")

/** Notes of pending work, checks silenced without a reason and tests that do not run. */
fun hiddenDebt(repository: Repository): List<String> {
    val baselines = repository.paths.filter(Baseline::containsMatchIn).map {
        "$it: a baseline hides warnings: fix them"
    }
    val code = repository.paths.filterNot { NotCode.containsMatchIn(it) || TheseRules.matches(it) }
    return baselines + code.flatMap { path -> debtIn(path, repository.read(path)) }
}

private fun debtIn(path: String, text: String): List<String> {
    if ('\u0000' in text) return emptyList() // An image or a library, not text.
    val skippedTests = when (path.substringAfterLast('.')) {
        "kt" -> SkippedKotlinTest.findAll(text)
        "ts" -> SkippedNodeTest.findAll(text)
        else -> emptySequence()
    }
    val unexplained = SilencedCheck.findAll(text).filterNot { silenced -> isExplained(path, text, silenced) }
    return PendingNote.findAll(text).problems(path, text, "what is put off goes to the accepted debt of the roadmap") +
        unexplained.problems(path, text, "say why in a comment, behind it or just above") +
        skippedTests.problems(path, text, "a test that does not run checks nothing")
}

/** A doc comment is not a reason: it says what the code is for. */
private fun isExplained(path: String, text: String, silenced: MatchResult): Boolean {
    val behind = text.substring(silenced.range.last + 1).substringBefore('\n')
    // Nothing can be written inside an XML tag, so its comment goes before the whole tag.
    val start = if (path.endsWith(".xml")) text.lastIndexOf('<', silenced.range.first) else silenced.range.first
    val above = text.take(start).substringBeforeLast('\n', "").substringAfterLast('\n').trim()
    return CommentBehind.containsMatchIn(behind) ||
        (CommentAbove.matches(above) && !SilencedCheck.containsMatchIn(above))
}

/** One problem for each thing found in [text], with its line. */
fun Sequence<MatchResult>.problems(path: String, text: String, whatToDo: String): List<String> = toList().map { found ->
    val line = text.take(found.range.first).count { it == '\n' } + 1
    "$path:$line: ${found.value.trim()}: $whatToDo"
}
