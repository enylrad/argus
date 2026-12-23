package es.enylrad.argus.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import es.enylrad.argus.core.designsystem.ArgusColors
import es.enylrad.argus.core.feature.Destinations
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.Screen

/** The whole app, the same on the phone and in a window: its home, and the screens its [features] bring. */
@Composable
fun ArgusApp(features: Set<Feature>, modifier: Modifier = Modifier) {
    val home = remember(features) { features.firstNotNullOfOrNull(Feature::home) ?: HomeWithButtons }
    // A set promises no order, and the buttons must not move from one build to the next.
    val ways = remember(features) {
        features.filter { it.home == null }.sortedBy { it.id.name }.mapNotNull(Feature::destinations)
    }
    val screens = remember(features) { features.mapNotNull(Feature::destinations).flatMap(Destinations::screens) }
    val backStack = rememberBackStack(screens)
    NavDisplay(
        backStack = backStack,
        modifier = modifier
            .fillMaxSize()
            .background(ArgusColors.background),
        onBack = backStack::goBack,
        entryProvider = entryProvider {
            entry<HomeKey> { Opaque { home.content(ways, backStack::open) } }
            screens.forEach { screen -> add(screen, goBack = backStack::goBack) }
        },
    )
}

private fun <Key : NavKey> EntryProviderScope<NavKey>.add(screen: Screen<Key>, goBack: () -> Unit) =
    addEntryProvider(clazz = screen.key) { key -> Opaque { screen.content(key, goBack) } }

/** Hides the screen behind: while the finger goes back, both are drawn. */
@Composable
private fun Opaque(screen: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArgusColors.background),
    ) {
        screen()
    }
}

@PreviewLightDark
@Composable
private fun ArgusAppPreview() {
    ArgusApp(features = emptySet())
}
