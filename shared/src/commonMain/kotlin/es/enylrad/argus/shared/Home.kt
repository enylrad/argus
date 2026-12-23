package es.enylrad.argus.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.navigation3.runtime.NavKey
import es.enylrad.argus.core.designsystem.ArgusButton
import es.enylrad.argus.core.designsystem.ArgusColors
import es.enylrad.argus.core.designsystem.ArgusSpacing
import es.enylrad.argus.core.designsystem.ArgusText
import es.enylrad.argus.core.feature.Destinations
import es.enylrad.argus.core.feature.Home
import es.enylrad.argus.core.feature.screen
import es.enylrad.argus.shared.resources.Res
import es.enylrad.argus.shared.resources.app_name
import es.enylrad.argus.shared.resources.nothing_to_see
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

/** The home of an app where no feature brings one. */
internal val HomeWithButtons = Home { ways, open -> HomeScreen(ways, onOpen = open) }

/** Opens the home. It is always at the bottom of the stack, so there is always something to draw. */
@Serializable
internal data object HomeKey : NavKey

/** A button for each feature with screens. */
@Composable
internal fun HomeScreen(destinations: List<Destinations>, onOpen: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ArgusText(stringResource(Res.string.app_name))
        ArgusText(stringResource(Res.string.nothing_to_see))
        for (destination in destinations) {
            ArgusButton(
                text = stringResource(destination.title),
                onClick = { onOpen(destination.start) },
                modifier = Modifier.padding(top = ArgusSpacing.small),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    val destinations = Destinations(Res.string.app_name, start = HomeKey, screens = listOf(screen<HomeKey> { _, _ -> }))
    HomeScreen(listOf(destinations), onOpen = {}, modifier = Modifier.background(ArgusColors.background))
}
