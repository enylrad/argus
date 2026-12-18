package es.enylrad.argus.core.feature

import androidx.navigation3.runtime.NavKey
import org.jetbrains.compose.resources.StringResource

/** The [screens] of a feature and the way in: a button that says [title] and opens [start]. */
class Destinations(val title: StringResource, val start: NavKey, val screens: List<Screen<*>>) {
    init {
        require(screens.any { it.key == start::class }) { "$start opens none of the screens of its feature" }
    }
}
