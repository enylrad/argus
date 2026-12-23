package es.enylrad.argus.core.feature

import org.jetbrains.compose.resources.StringResource
import kotlin.jvm.JvmInline

/**
 * One number worth watching. Declaring it is enough to list it, plot it, record it and export it.
 *
 * Its [range] is the one of its chart, and its [number] is null when the reading cannot say it.
 */
class Measure<in Reading : Any>(
    val id: MeasureId,
    val name: StringResource,
    val unit: MeasureUnit,
    val range: ClosedFloatingPointRange<Float>,
    val number: (Reading) -> Float?,
)

/** The name of a measure in the recordings, such as `eyes.left`. It never changes, or the old ones would lose it. */
@JvmInline
value class MeasureId(val name: String)

/** The [measures] that are listed together under a [title]. */
class MeasureGroup<in Reading : Any>(val title: StringResource, val measures: List<Measure<Reading>>)
