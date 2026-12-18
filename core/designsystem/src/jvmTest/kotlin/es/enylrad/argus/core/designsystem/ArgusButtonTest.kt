package es.enylrad.argus.core.designsystem

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ArgusButtonTest {
    @Test
    fun itWorksWithAFingerAndWithAKeyboard() = runComposeUiTest {
        var timesPressed = 0
        setContent { ArgusButton(text = "Open", onClick = { timesPressed++ }) }
        val button = onNodeWithText("Open")

        button.performClick()
        assertEquals(1, timesPressed)

        button.requestFocus()
        button.performKeyInput {
            pressKey(Key.Enter)
            pressKey(Key.Spacebar)
        }
        assertEquals(3, timesPressed)
    }

    @Test
    fun itIsAnnouncedAsAButton() = runComposeUiTest {
        setContent { ArgusButton(text = "Open", onClick = {}) }

        onNodeWithText("Open").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }

    @Test
    fun aShortTextIsStillEasyToPress() = runComposeUiTest {
        setContent { ArgusButton(text = "i", onClick = {}) }

        onNodeWithText("i").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
    }
}
