package es.enylrad.argus.core.feature

import androidx.compose.runtime.Composable

/**
 * What a feature follows in the face, and what is shown of it. Everything comes from the readings of its detector.
 *
 * The [detector] creates a new one each time it is called. The [card] goes below the live image or, when it is small,
 * beside it.
 */
class Insight<Reading : Any>(
    val detector: () -> Detector<Reading>,
    val card: (@Composable (reading: Reading, isSmall: Boolean) -> Unit)? = null,
    val overlays: List<Overlay<Reading>> = emptyList(),
    val measures: List<MeasureGroup<Reading>> = emptyList(),
)
