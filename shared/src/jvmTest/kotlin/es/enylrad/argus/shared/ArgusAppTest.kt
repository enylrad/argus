package es.enylrad.argus.shared

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ArgusAppTest {
    @Test
    fun theAppSaysItsName() = runComposeUiTest {
        setContent { ArgusApp() }

        onNodeWithText("Argus").assertIsDisplayed()
    }
}
