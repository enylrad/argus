package es.enylrad.argus.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation3.runtime.NavKey
import es.enylrad.argus.core.designsystem.ArgusButton
import es.enylrad.argus.core.designsystem.ArgusText
import es.enylrad.argus.core.feature.Destinations
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import es.enylrad.argus.core.feature.Home
import es.enylrad.argus.core.feature.screen
import es.enylrad.argus.shared.resources.Res
import es.enylrad.argus.shared.resources.open_apples
import es.enylrad.argus.shared.resources.open_pears
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import kotlin.test.Test
import kotlin.test.assertTrue

@Serializable
private data class Apples(val count: Int) : NavKey

@Serializable
private data object Pears : NavKey

private object AppleFeature : Feature {
    override val id = FeatureId("apples")
    override val destinations = Destinations(
        title = Res.string.open_apples,
        start = Apples(count = 7),
        screens = listOf(
            screen<Apples> { apples, goBack ->
                Column {
                    ArgusText("${apples.count} apples")
                    // As fast as a finger can be, before the screen has gone.
                    ArgusButton("Back twice", onClick = { repeat(2) { goBack() } })
                }
            },
        ),
    )
}

private object PearFeature : Feature {
    override val id = FeatureId("pears")
    override val destinations = Destinations(
        title = Res.string.open_pears,
        start = Pears,
        screens = listOf(screen<Pears> { _, goBack -> ArgusButton("Back from the pears", onClick = goBack) }),
    )
}

/** The same pears, in a feature that also brings the home. */
private object PearTree : Feature by PearFeature {
    override val home = Home { ways, open ->
        Column {
            ArgusText("Pear tree: ${ways.map { stringResource(it.title) }}")
            ArgusButton("To the apples", onClick = { open(Apples(count = 7)) })
            ArgusButton("To the pears", onClick = { open(Pears) })
        }
    }
}

private object FeatureWithoutScreens : Feature {
    override val id = FeatureId("nothing")
}

@OptIn(ExperimentalTestApi::class)
class ArgusAppTest {
    @Test
    fun theAppSaysItsName() = runComposeUiTest {
        setContent { ArgusApp(features = emptySet()) }

        onNodeWithText("Argus").assertIsDisplayed()
    }

    @Test
    fun aFeatureOpensFromTheHomeAndComesBack() = runComposeUiTest {
        setContent { ArgusApp(features = setOf(FeatureWithoutScreens, PearFeature)) }

        onNodeWithText("Open pears").performClick()
        onNodeWithText("Argus").assertDoesNotExist()

        onNodeWithText("Back from the pears").performClick()
        onNodeWithText("Argus").assertIsDisplayed()
    }

    @Test
    fun theButtonsAreAlwaysInTheSameOrder() {
        for (features in listOf(setOf(AppleFeature, PearFeature), setOf(PearFeature, AppleFeature))) {
            runComposeUiTest {
                setContent { ArgusApp(features) }

                val apples = onNodeWithText("Open apples").getUnclippedBoundsInRoot()
                val pears = onNodeWithText("Open pears").getUnclippedBoundsInRoot()
                assertTrue(apples.bottom <= pears.top, "the apples go first")
            }
        }
    }

    @Test
    fun theHomeOfAFeatureGetsTheWaysInToTheOthers() = runComposeUiTest {
        setContent { ArgusApp(features = setOf(PearTree, AppleFeature)) }

        onNodeWithText("Argus").assertDoesNotExist()
        onNodeWithText("Pear tree: [Open apples]").assertIsDisplayed()
    }

    @Test
    fun theHomeOfAFeatureOpensAnyScreenAndIsBehindIt() = runComposeUiTest {
        setContent { ArgusApp(features = setOf(PearTree, AppleFeature)) }

        for ((way, back) in mapOf("To the apples" to "Back twice", "To the pears" to "Back from the pears")) {
            onNodeWithText(way).performClick()
            onNodeWithText("Pear tree: [Open apples]").assertDoesNotExist()

            onNodeWithText(back).performClick()
            onNodeWithText("Pear tree: [Open apples]").assertIsDisplayed()
        }
    }

    @Test
    fun pressingTwiceOpensOnce() = runComposeUiTest {
        setContent { ArgusApp(features = setOf(PearFeature)) }

        // Both presses arrive before the screen has changed.
        mainClock.autoAdvance = false
        repeat(2) { onNodeWithText("Open pears").performSemanticsAction(SemanticsActions.OnClick) }
        mainClock.autoAdvance = true
        onNodeWithText("Back from the pears").performClick()

        onNodeWithText("Argus").assertIsDisplayed()
    }

    @Test
    fun goingBackTwiceStaysAtTheHome() = runComposeUiTest {
        setContent { ArgusApp(features = setOf(AppleFeature)) }

        onNodeWithText("Open apples").performClick()
        onNodeWithText("Back twice").performClick()

        onNodeWithText("Argus").assertIsDisplayed()
    }

    @Test
    fun theOpenScreenIsKeptWhenThePhoneClosesTheApp() = runComposeUiTest {
        var saved = SaveableStateRegistry(restoredValues = null, canBeSaved = { true })
        var isOpen by mutableStateOf(true)
        setContent {
            if (isOpen) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides saved) {
                    ArgusApp(features = setOf(AppleFeature, PearFeature))
                }
            }
        }
        onNodeWithText("Open apples").performClick()

        val values = runOnIdle { saved.performSave() }
        isOpen = false
        waitForIdle()
        saved = SaveableStateRegistry(restoredValues = values, canBeSaved = { true })
        isOpen = true

        onNodeWithText("7 apples").assertIsDisplayed()
    }
}
