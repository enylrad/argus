package es.enylrad.argus.quality

import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

private const val INTERNET = "android.permission.INTERNET"
private const val PANEL_LINK = ":feature:panel-link"

/** The image can only leave the phone through the panel link, and the build anybody can install has no way out. */
class PublishedBuildTest {
    /** What Gradle produced: see `PublishedBuild.kt` in `build-logic`. */
    private fun published(file: String) =
        checkNotNull(javaClass.getResourceAsStream("/published-build/$file")) { "Gradle did not leave $file" }

    private val manifest = published("AndroidManifest.xml").bufferedReader().use { it.readText() }
    private val modules = published("modules.properties").use { Properties().apply { load(it) } }
        .getProperty("modules").split(",")

    @Test
    fun thePublishedBuildHasNoWayOut() = assertNoProblems(waysOut(manifest, modules))

    @Test
    fun whatIsReadIsTheWholeApp() {
        assertContains(modules, ":shared")
        assertContains(permissionsIn(manifest), "es.enylrad.argus.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")
    }

    @Test
    fun theInternetPermissionIsAWayOut() {
        for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
            val withInternet = """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <uses-permission android:name="android.permission.CAMERA" />
                    <$tag android:name="android.permission.INTERNET" />
                </manifest>
            """.trimIndent()

            val expected = "the published build asks for android.permission.INTERNET: find which library brings it, " +
                "and take it out with tools:node=\"remove\" in the manifest of androidApp/src/release"
            assertEquals(listOf(expected), waysOut(withInternet, listOf(":androidApp")))
        }
    }

    @Test
    fun thePanelLinkIsAWayOut() {
        val expected = listOf("the published build has :feature:panel-link inside: only debug and lab may have it")
        assertEquals(expected, waysOut("<manifest />", listOf(":androidApp", ":shared", PANEL_LINK)))
    }
}

private fun waysOut(manifest: String, modules: List<String>): List<String> = buildList {
    if (INTERNET in permissionsIn(manifest)) {
        add(
            "the published build asks for $INTERNET: find which library brings it, " +
                "and take it out with tools:node=\"remove\" in the manifest of androidApp/src/release",
        )
    }
    if (PANEL_LINK in modules) add("the published build has $PANEL_LINK inside: only debug and lab may have it")
}

/** Android also accepts a permission in `uses-permission-sdk-23`, for the phones from that version on. */
private fun permissionsIn(manifest: String): List<String> {
    val tags = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(manifest.byteInputStream()).getElementsByTagName("*")
    return (0 until tags.length).map(tags::item)
        .filter { it.nodeName.startsWith("uses-permission") }
        .map { it.attributes.getNamedItem("android:name").nodeValue }
}
