package es.enylrad.argus.core.session

import androidx.compose.runtime.Composable
import es.enylrad.argus.core.feature.Insight
import es.enylrad.argus.core.feature.MeasureId
import es.enylrad.argus.core.feature.OverlayId
import es.enylrad.argus.core.feature.OverlayScope
import es.enylrad.argus.core.vision.Face

/** What an [insight] says of one image. It shows its card, draws its overlays and gives its numbers by itself. */
class Conclusion<Reading : Any>(val insight: Insight<Reading>, val reading: Reading) {
    /** Shows nothing when its insight has no card. */
    @Composable
    fun Card(isSmall: Boolean) {
        insight.card?.invoke(reading, isSmall)
    }

    /** Draws its overlays that are [on], one over another. */
    fun draw(scope: OverlayScope, face: Face, on: Set<OverlayId>) =
        insight.overlays.filter { it.id in on }.forEach { it.draw(scope, face, reading) }

    /** All its measures, each one with null when its number cannot be said. They are calculated each time. */
    fun numbers(): Map<MeasureId, Float?> =
        insight.measures.flatMap { it.measures }.associate { it.id to it.number(reading) }
}
