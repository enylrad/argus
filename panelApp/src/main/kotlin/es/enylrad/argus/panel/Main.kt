package es.enylrad.argus.panel

import androidx.compose.ui.window.singleWindowApplication
import dev.zacsweers.metro.createGraph
import es.enylrad.argus.shared.ArgusApp

/** The panel for the computer. It opens the shared app until it has screens of its own. */
fun main() {
    val features = createGraph<PanelGraph>().features
    singleWindowApplication(title = "Argus") { ArgusApp(features) }
}
