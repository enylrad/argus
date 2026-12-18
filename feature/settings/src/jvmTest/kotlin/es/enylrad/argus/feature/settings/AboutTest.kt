package es.enylrad.argus.feature.settings

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.feature.settings.ui.About
import es.enylrad.argus.feature.settings.ui.AboutScreen
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AboutTest {
    @Test
    fun theFeatureOpensWithAbout() =
        assertEquals(About, SettingsFeature(AppVersion("1.2.3")).destinations.start)

    @Test
    fun itSaysWhichVersionIsRunning() = runComposeUiTest {
        setContent { AboutScreen(AppVersion("1.2.3"), onBack = {}) }

        onNodeWithText("Argus").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        onNodeWithText("Version 1.2.3").assertIsDisplayed()
    }

    @Test
    fun itGoesBack() = runComposeUiTest {
        var timesBack = 0
        setContent { AboutScreen(AppVersion("1.2.3"), onBack = { timesBack++ }) }

        onNodeWithText("Back").performClick()

        assertEquals(1, timesBack)
    }
}
