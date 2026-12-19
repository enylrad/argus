package es.enylrad.argus.quality

import com.lemonappdev.konsist.api.Konsist
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.writeText

private const val FEATURES = "es.enylrad.argus.feature."
private const val MANIFEST = "es.enylrad.argus.core.feature.Feature"
private const val KOIN = "org.koin."
private const val KOIN_ANNOTATIONS = "org.koin.core.annotation."

private val Compose = listOf("androidx.compose.", "org.jetbrains.compose.")
private val Android = listOf("android.", "androidx.", "com.google.android.")
private val Network = listOf(
    "io.ktor.",
    "java.net.",
    "javax.net.",
    "java.nio.channels.SocketChannel",
    "java.nio.channels.ServerSocketChannel",
    "java.nio.channels.AsynchronousSocketChannel",
    "android.net.http.",
    "android.net.LocalSocket",
    "android.webkit.",
    "okhttp3.",
    "platform.Network.",
)

/** The rules of `docs/ARCHITECTURE.md` about what a file may use: [forbids] takes its path and a name it uses. */
enum class UseRule(val reason: String, val forbids: (path: String, name: String) -> Boolean) {
    FeaturesOnlyThroughContracts(
        "a feature only uses the contract of another",
        { path, name ->
            val other = name.substringAfter(FEATURES, "").substringBefore('.')
            val own = featureOf(path)
            own != null && other.isNotEmpty() && other != own && !name.startsWith("$FEATURES$other.contract.")
        },
    ),
    CoreKnowsNoFeature("the core does not use features", { path, name ->
        path.startsWith("core/") && name.startsWith(FEATURES)
    }),
    ModelIsPlainKotlin("model/ does not know Compose, Android or the network", { path, name ->
        "/model/" in path && name.startsWithAny(Compose + Android + Network)
    }),
    OnlyTheCameraModuleSeesTheCamera("only core/camera uses CameraX and MediaPipe", { path, name ->
        !path.startsWith("core/camera/") && name.startsWithAny(listOf("androidx.camera.", "com.google.mediapipe."))
    }),
    OnlyTheDesignSystemUsesMaterial("only core/designsystem uses Material", { path, name ->
        !path.startsWith("core/designsystem/") && name.startsWith("androidx.compose.material")
    }),

    /** The panel runs on the computer: the image is already out of the phone when it arrives there. */
    OnlyThePanelLinkUsesTheNetwork("only feature/panel-link uses the network of the phone", { path, name ->
        !path.startsWith("feature/panel-link/") && !path.startsWith("panelApp/") && name.startsWithAny(Network)
    }),

    /** What a class needs arrives in its constructor: one that asks Koin hides it, and cannot be tested without it. */
    OnlyTheAppsAskKoin("a feature and the core only use the annotations of Koin", { path, name ->
        path.startsWithAny(listOf("feature/", "core/")) &&
            name.startsWith(KOIN) && !name.startsWith(KOIN_ANNOTATIONS)
    }),
}

/** The package of a feature is the name of its folder without hyphens. */
private fun featureOf(path: String): String? =
    path.takeIf { it.startsWith("feature/") }?.split('/')?.get(1)?.replace("-", "")

private fun String.startsWithAny(prefixes: List<String>) = prefixes.any(::startsWith)

/** A name with its package, written in the code instead of imported. */
private val FullName = Regex("""\b[a-z]\w*(\.[a-z]\w*)+(\.\w+)*""")

/** What each Kotlin file names from outside itself: its imports and the full names in its code, by its path. */
fun namesUsed(repository: Repository): Map<String, Set<String>> {
    // Konsist only reads files from the disk, and the made-up repositories are not there.
    val folder = createTempDirectory("argus-architecture").toRealPath()
    try {
        repository.paths.filter { it.endsWith(".kt") }.forEach { path ->
            folder.resolve(path).apply { parent.createDirectories() }.writeText(repository.read(path))
        }
        return Konsist.scopeFromExternalDirectory(folder.toString()).files.associate { file ->
            val imports = file.imports.map { it.name }
            val code = file.text.replace(KotlinComment, "").lines()
                .filterNot { it.startsWith("import ") || it.startsWith("package ") }
            val path = folder.relativize(Path.of(file.path)).invariantSeparatorsPathString
            path to imports.toSet() + code.flatMap { line -> FullName.findAll(line).map(MatchResult::value) }
        }
    } finally {
        folder.toFile().deleteRecursively()
    }
}

/** Neither these tests nor the setup of Gradle reach the phone or the panel, and the trial is an app of its own. */
private val OutsideTheApp = Regex("^(quality|build-logic|trial)/")

/** Files that use what the architecture does not let them use. */
fun forbiddenUses(repository: Repository): List<String> = forbiddenUses(namesUsed(repository))

/** Same check over an already-scanned map from [namesUsed], so tests can scan the repository once. */
fun forbiddenUses(namesByPath: Map<String, Set<String>>): List<String> = namesByPath
    .filterKeys { path -> !OutsideTheApp.containsMatchIn(path) }
    .flatMap { (path, names) ->
        UseRule.entries.flatMap { rule ->
            names.filter { name -> rule.forbids(path, name) }.map { name -> "$path: $name: ${rule.reason}" }
        }
    }

/** What lets the apps find a feature. Without one of them, Koin leaves it out without a word. */
private val Announcement = listOf("Module", "Configuration", "ComponentScan", "Singleton")
private val ManifestFile = Regex("^feature/.*/src/[^/]*Main/")

/** Features that would not reach the app: what the file of each manifest lacks. */
fun featuresLeftOut(namesByPath: Map<String, Set<String>>): List<String> = namesByPath
    .filter { (path, names) -> ManifestFile.containsMatchIn(path) && MANIFEST in names }
    .flatMap { (path, names) ->
        Announcement.filterNot { "$KOIN_ANNOTATIONS$it" in names }
            .map { "$path: it does not use @$it, so the feature would not reach the app" }
    }

/**
 * Words of drowsiness, identity and age. "Owner" is left out, because Android also calls so whoever has a lifecycle: a
 * review has to see that one.
 */
private val FeatureWords = setOf(
    "drowsy", "drowsiness", "sleep", "sleepy", "asleep", "awake", "tired", "microsleep", "yawn", "nod",
    "identity", "faceprint", "age",
)
private val Word = Regex("""[A-Z]?[a-z]+|[A-Z]+(?![a-z])""")
private val CoreCode = Regex("""^core/.*\.(kts?|xml)$""")

/** Words of a feature in the core, also inside a name (`ageRange`), a comment, a text or the path of a file. */
fun featureWordsInTheCore(repository: Repository): List<String> = repository.paths.filter(CoreCode::matches)
    .flatMap { path -> featureWordsIn(path, path) + featureWordsIn(path, repository.read(path)) }

private fun featureWordsIn(path: String, text: String): List<String> = Word.findAll(text)
    .filter { word -> word.value.lowercase().let { it in FeatureWords || it.removeSuffix("s") in FeatureWords } }
    .problems(path, text, "the core has no word of a feature")
