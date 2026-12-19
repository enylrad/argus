package es.enylrad.argus.panel

import androidx.compose.ui.window.singleWindowApplication
import es.enylrad.argus.shared.ArgusApp
import es.enylrad.argus.shared.features
import org.koin.plugin.module.dsl.startKoin

/** The panel for the computer. It opens the shared app until it has screens of its own. */
fun main() {
    val features = startKoin<PanelGraph>().features
    singleWindowApplication(title = "Argus") { ArgusApp(features) }
}
