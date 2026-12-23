package es.enylrad.argus.core.feature

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

/** The screen the app opens with. It gets the ways in to the other features, and opens their screens and its own. */
class Home(val content: @Composable (ways: List<Destinations>, open: (NavKey) -> Unit) -> Unit)
