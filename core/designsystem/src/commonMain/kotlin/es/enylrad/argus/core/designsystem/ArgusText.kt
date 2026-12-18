package es.enylrad.argus.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark

/** A text that can be read on the background of the app. */
@Composable
fun ArgusText(text: String, modifier: Modifier = Modifier) {
    BasicText(text = text, modifier = modifier, style = TextStyle(color = ArgusColors.content))
}

@PreviewLightDark
@Composable
private fun ArgusTextPreview() {
    ArgusText(text = "Argus", modifier = Modifier.background(ArgusColors.background))
}
