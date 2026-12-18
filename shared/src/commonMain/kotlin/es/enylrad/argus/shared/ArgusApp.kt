package es.enylrad.argus.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import es.enylrad.argus.core.designsystem.ArgusColors
import es.enylrad.argus.core.designsystem.ArgusText
import es.enylrad.argus.shared.resources.Res
import es.enylrad.argus.shared.resources.app_name
import es.enylrad.argus.shared.resources.nothing_to_see
import org.jetbrains.compose.resources.stringResource

/** The whole app, the same on the phone and in a window. */
@Composable
fun ArgusApp(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArgusColors.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ArgusText(stringResource(Res.string.app_name))
        ArgusText(stringResource(Res.string.nothing_to_see))
    }
}

@PreviewLightDark
@Composable
private fun ArgusAppPreview() {
    ArgusApp()
}
