package es.enylrad.argus.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import es.enylrad.argus.shared.resources.Res
import es.enylrad.argus.shared.resources.app_name
import es.enylrad.argus.shared.resources.nothing_to_see
import org.jetbrains.compose.resources.stringResource

/** The whole app, the same on the phone and in a window. Its look is a placeholder until there is a design system. */
@Composable
fun ArgusApp(modifier: Modifier = Modifier) {
    val darkTheme = isSystemInDarkTheme()
    val textStyle = TextStyle(color = if (darkTheme) Color.White else Color.Black)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (darkTheme) Color.Black else Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(text = stringResource(Res.string.app_name), style = textStyle)
        BasicText(text = stringResource(Res.string.nothing_to_see), style = textStyle)
    }
}

@PreviewLightDark
@Composable
private fun ArgusAppPreview() {
    ArgusApp()
}
