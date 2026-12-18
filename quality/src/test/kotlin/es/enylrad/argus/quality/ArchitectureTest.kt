package es.enylrad.argus.quality

import es.enylrad.argus.quality.UseRule.CoreKnowsNoFeature
import es.enylrad.argus.quality.UseRule.FeaturesOnlyThroughContracts
import es.enylrad.argus.quality.UseRule.ModelIsPlainKotlin
import es.enylrad.argus.quality.UseRule.OnlyTheCameraModuleSeesTheCamera
import es.enylrad.argus.quality.UseRule.OnlyTheDesignSystemUsesMaterial
import es.enylrad.argus.quality.UseRule.OnlyThePanelLinkUsesTheNetwork
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ArchitectureTest {
    @Test
    fun everyFileUsesOnlyWhatItMay() = assertNoProblems(forbiddenUses(thisRepositoryNames))

    @Test
    fun theCoreDoesNotSpeakAboutFeatures() = assertNoProblems(featureWordsInTheCore(thisRepository))

    /** If Konsist stopped understanding the code, every rule would pass. */
    @Test
    fun everyKotlinFileIsRead() {
        assertEquals(thisRepository.paths.filter { it.endsWith(".kt") }.toSet(), thisRepositoryNames.keys)
        val app = thisRepositoryNames.getValue("shared/src/commonMain/kotlin/es/enylrad/argus/shared/ArgusApp.kt")
        assertContains(app, "androidx.compose.ui.graphics.Color")
    }

    @Test
    fun whatARuleForbidsIsFound() {
        for ((rule, path, name) in FORBIDDEN) {
            assertEquals(listOf("$path: $name: ${rule.reason}"), forbiddenUses(importing(path, name)))
        }
    }

    @Test
    fun everyRuleHasAnExampleThatBreaksIt() =
        assertEquals(UseRule.entries.toSet(), FORBIDDEN.map { (rule) -> rule }.toSet())

    @Test
    fun whatTheRulesAllowIsNotFound() {
        for ((path, name) in ALLOWED) {
            assertEquals(emptyList(), forbiddenUses(importing(path, name)), "$path can use $name")
        }
    }

    @Test
    fun aFullNameCountsAsAnImport() {
        val path = "feature/age/src/commonMain/kotlin/A.kt"
        val code = """
            /** Not [java.net.Socket]. */
            val a = es.enylrad.argus.feature.identity.model.Likeness(1)
        """.trimIndent()

        val expected =
            "$path: es.enylrad.argus.feature.identity.model.Likeness: a feature only uses the contract of another"
        assertEquals(listOf(expected), forbiddenUses(madeUpRepository(path to code)))
    }

    @Test
    fun aWordOfAFeatureIsFoundInTheCore() {
        val repository = madeUpRepository(
            "core/session/src/commonMain/kotlin/A.kt" to "val image = 1\nval lastYawns = message // FACEPRINT",
            "core/identity/build.gradle.kts" to "",
            "core/vision/src/commonMain/kotlin/Matrix.kt" to
                "val identity = Matrix.identity()\nval frameAge = 1\nval keepAwake = true",
            "core/camera/src/androidMain/kotlin/B.kt" to "val usage = LocalLifecycleOwner.current",
            "feature/age/src/commonMain/kotlin/C.kt" to "val age = 34",
        )

        val expected = listOf(
            "core/session/src/commonMain/kotlin/A.kt:2: Yawns: the core has no word of a feature",
            "core/session/src/commonMain/kotlin/A.kt:2: FACEPRINT: the core has no word of a feature",
            "core/identity/build.gradle.kts:1: identity: the core has no word of a feature",
        )
        assertEquals(expected, featureWordsInTheCore(repository))
    }

    private companion object {
        val thisRepositoryNames: Map<String, Set<String>> by lazy { namesUsed(thisRepository) }
        val FORBIDDEN = listOf(
            Triple(
                FeaturesOnlyThroughContracts,
                "feature/panel-link/src/commonMain/kotlin/A.kt",
                "es.enylrad.argus.feature.drowsiness.model.Level",
            ),
            Triple(
                CoreKnowsNoFeature,
                "core/session/src/commonMain/kotlin/A.kt",
                "es.enylrad.argus.feature.live.contract.A",
            ),
            Triple(
                ModelIsPlainKotlin,
                "feature/age/src/commonMain/kotlin/model/A.kt",
                "androidx.compose.ui.geometry.Offset",
            ),
            Triple(ModelIsPlainKotlin, "feature/age/src/androidMain/kotlin/model/A.kt", "android.graphics.Bitmap"),
            Triple(
                OnlyTheCameraModuleSeesTheCamera,
                "feature/live/src/androidMain/kotlin/A.kt",
                "androidx.camera.core.Preview",
            ),
            Triple(
                OnlyTheCameraModuleSeesTheCamera,
                "core/vision/src/androidMain/kotlin/A.kt",
                "com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker",
            ),
            Triple(
                OnlyTheDesignSystemUsesMaterial,
                "feature/live/src/commonMain/kotlin/A.kt",
                "androidx.compose.material3.Text",
            ),
            Triple(
                OnlyThePanelLinkUsesTheNetwork,
                "core/telemetry/src/commonMain/kotlin/A.kt",
                "io.ktor.client.HttpClient",
            ),
            Triple(OnlyThePanelLinkUsesTheNetwork, "androidApp/src/main/kotlin/A.kt", "java.net.Socket"),
        )

        val ALLOWED = listOf(
            "feature/age/src/commonMain/kotlin/A.kt" to "es.enylrad.argus.feature.identity.contract.Owner",
            "feature/panel-link/src/commonMain/kotlin/A.kt" to "es.enylrad.argus.feature.panellink.model.Message",
            "feature/age/src/commonMain/kotlin/model/A.kt" to "es.enylrad.argus.core.vision.FaceObservation",
            "core/session/src/commonMain/kotlin/A.kt" to "es.enylrad.argus.core.feature.Feature",
            "core/camera/src/androidMain/kotlin/A.kt" to "androidx.camera.core.Preview",
            "core/designsystem/src/commonMain/kotlin/A.kt" to "androidx.compose.material3.Text",
            "feature/live/src/commonMain/kotlin/A.kt" to "androidx.compose.foundation.layout.Column",
            "feature/panel-link/src/jvmMain/kotlin/A.kt" to "io.ktor.server.engine.embeddedServer",
            "panelApp/src/main/kotlin/A.kt" to "java.net.ServerSocket",
            "shared/src/commonMain/kotlin/A.kt" to "es.enylrad.argus.feature.age.AgeFeature",
        )

        fun importing(path: String, name: String) = madeUpRepository(path to "package a\nimport $name\nval a = 1")
    }
}
