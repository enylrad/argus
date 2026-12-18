package es.enylrad.argus.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The colors of the app, in light and in dark. Black and white are placeholders until the real ones are chosen. */
object ArgusColors {
    val background: Color
        @Composable get() = if (isSystemInDarkTheme()) Color.Black else Color.White

    /** What is drawn over [background]. */
    val content: Color
        @Composable get() = if (isSystemInDarkTheme()) Color.White else Color.Black
}
