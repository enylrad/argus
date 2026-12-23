package es.enylrad.argus.core.feature

import kotlin.jvm.JvmInline

/**
 * Everything a feature brings to the app. Adding one is its module plus one line in `shared`.
 *
 * What it does not bring stays null, so a new kind of part does not touch the features that do without it.
 */
interface Feature {
    /** Tells it from the others. It is never shown. */
    val id: FeatureId

    val destinations: Destinations? get() = null

    val insight: Insight<*>? get() = null

    /** Only one feature can bring it. Without any, the app opens with a button for each feature. */
    val home: Home? get() = null
}

/** The name of a feature in the code, such as `settings`. */
@JvmInline
value class FeatureId(val name: String)
