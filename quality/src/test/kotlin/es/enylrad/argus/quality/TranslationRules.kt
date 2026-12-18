package es.enylrad.argus.quality

import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

/** Languages the product translates every shared text to, besides the default English (`values/`). */
private val ProductLocales = listOf("es")

private val BaseStrings = Regex("""^(.+/src/commonMain/composeResources)/values/strings\.xml$""")
private val LocaleStrings = Regex("""^(.+/src/commonMain/composeResources)/values-([a-z]{2})/strings\.xml$""")
private val FormatPlaceholder = Regex("""%(?:\d+\$)?[-+# 0,(]*(?:\d+)?(?:\.\d+)?[sdfxXeEgGcbBhH]""")

/**
 * Shared Compose texts whose translation is missing, orphaned or uses different format placeholders.
 *
 * Android Lint checks `res/values/` for Android modules, not Compose Multiplatform `composeResources/`.
 */
fun missingTranslations(repository: Repository): List<String> {
    val baseFiles = repository.paths.mapNotNull { path ->
        BaseStrings.matchEntire(path)?.let { match -> match.groupValues[1] to path }
    }.toMap()
    val orphanLocales = repository.paths.mapNotNull { path ->
        val match = LocaleStrings.matchEntire(path) ?: return@mapNotNull null
        val resourcesDir = match.groupValues[1]
        val locale = match.groupValues[2]
        if (locale in ProductLocales && resourcesDir !in baseFiles) {
            "$path: has no matching $resourcesDir/values/strings.xml"
        } else {
            null
        }
    }
    val problems = baseFiles.entries.sortedBy { it.value }.flatMap { (resourcesDir, basePath) ->
        checkModuleTranslations(repository, resourcesDir, basePath)
    }
    return problems + orphanLocales.sorted()
}

private fun checkModuleTranslations(repository: Repository, resourcesDir: String, basePath: String): List<String> {
    val baseEntries = parseStrings(repository.read(basePath))
    val translatable = baseEntries.filterValues { it.translatable }
    return ProductLocales.flatMap { locale ->
        val localePath = "$resourcesDir/values-$locale/strings.xml"
        when {
            localePath !in repository.paths ->
                if (translatable.isEmpty()) emptyList() else listOf("$basePath: missing $localePath")

            else -> compareEntries(
                basePath = basePath,
                baseEntries = baseEntries,
                translatable = translatable,
                localePath = localePath,
                translated = parseStrings(repository.read(localePath)),
            )
        }
    }
}

private fun compareEntries(
    basePath: String,
    baseEntries: Map<String, StringEntry>,
    translatable: Map<String, StringEntry>,
    localePath: String,
    translated: Map<String, StringEntry>,
): List<String> = buildList {
    for (name in translatable.keys.sorted()) {
        if (name !in translated) {
            add("$localePath: missing translation for \"$name\"")
        }
    }
    for (name in translated.keys.sorted()) {
        if (name !in baseEntries) {
            add("$localePath: \"$name\" does not exist in $basePath")
        }
    }
    for ((name, base) in translatable.entries.sortedBy { it.key }) {
        val translation = translated[name] ?: continue
        if (placeholdersOf(base.text) != placeholdersOf(translation.text)) {
            add("$localePath: \"$name\" does not match the format placeholders of $basePath")
        }
    }
}

private data class StringEntry(val text: String, val translatable: Boolean)

private fun parseStrings(xml: String): Map<String, StringEntry> {
    val tags = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(xml.byteInputStream()).getElementsByTagName("string")
    return buildMap {
        for (index in 0 until tags.length) {
            val element = tags.item(index) as Element
            val name = element.getAttribute("name")
            val translatable = element.getAttribute("translatable") != "false"
            put(name, StringEntry(text = element.textContent, translatable = translatable))
        }
    }
}

private fun placeholdersOf(text: String): List<String> =
    FormatPlaceholder.findAll(text.replace("%%", "")).map { it.value }.sorted().toList()
