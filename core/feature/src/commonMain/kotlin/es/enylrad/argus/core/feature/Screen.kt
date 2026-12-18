package es.enylrad.argus.core.feature

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer
import kotlin.reflect.KClass

/**
 * One screen of a feature. Create it with [screen].
 *
 * Its [key] is a `data object`, or a `data class` with what the screen needs to open. The [serializer] goes with it
 * because without one everything works until the phone has to save which screens were open, and then the app closes.
 */
class Screen<Key : NavKey>(
    val key: KClass<Key>,
    val serializer: KSerializer<Key>,
    val content: @Composable (key: Key, goBack: () -> Unit) -> Unit,
)

/** The screen that [Key] opens. The key has to be `@Serializable`. */
inline fun <reified Key : NavKey> screen(
    noinline content: @Composable (key: Key, goBack: () -> Unit) -> Unit,
): Screen<Key> = Screen(Key::class, serializer(), content)
