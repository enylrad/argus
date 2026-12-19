package es.enylrad.argus.panel

import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.shared.features
import org.koin.plugin.module.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals

/** Koin joins the pieces when the program starts, so this starts the real graph. */
class PanelGraphTest {
    @Test
    fun everyFeatureIsCreatedAndHasItsOwnId() {
        val ids = koinApplication<PanelGraph>().features.map(Feature::id)

        assertEquals(ids.distinct(), ids)
    }
}
