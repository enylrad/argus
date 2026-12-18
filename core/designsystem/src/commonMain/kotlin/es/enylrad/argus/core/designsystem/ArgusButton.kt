package es.enylrad.argus.core.designsystem

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** The smallest size Android recommends for what is pressed with a finger. */
private val MinTouchSize = 48.dp
private val BorderWidth = 1.dp
private val FocusedBorderWidth = 3.dp

/** A button with a text. Its border gets wider with the focus, so whoever uses a keyboard sees where they are. */
@Composable
fun ArgusButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    Box(
        modifier = modifier
            .border(width = if (isFocused) FocusedBorderWidth else BorderWidth, color = ArgusColors.content)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .sizeIn(minWidth = MinTouchSize, minHeight = MinTouchSize)
            .padding(ArgusSpacing.small),
        contentAlignment = Alignment.Center,
    ) {
        ArgusText(text)
    }
}

@PreviewLightDark
@Composable
private fun ArgusButtonPreview() {
    ArgusButton(text = "About", onClick = {}, modifier = Modifier.background(ArgusColors.background))
}
