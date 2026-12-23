package es.enylrad.argus.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import es.enylrad.argus.core.feature.Screen
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.serializer

/** The screens that are open, with the last one on top. They are kept when the phone closes the app to free memory. */
@Composable
internal fun rememberBackStack(screens: List<Screen<*>>): NavBackStack<NavKey> {
    val configuration = remember(screens) { savedStateOf(screens) }
    return rememberNavBackStack(configuration, HomeKey)
}

/** Opens a screen, unless it is the one on top: pressing a button twice does not open it twice. */
internal fun MutableList<NavKey>.open(key: NavKey) {
    if (last() != key) add(key)
}

/** Leaves the screen on top. The home stays, also when the button is pressed again while the screen goes away. */
internal fun MutableList<NavKey>.goBack() {
    if (size > 1) removeAt(lastIndex)
}

private fun savedStateOf(screens: List<Screen<*>>) = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(HomeKey::class, serializer())
            screens.forEach { screen -> add(screen) }
        }
    }
}

private fun <Key : NavKey> PolymorphicModuleBuilder<NavKey>.add(screen: Screen<Key>) =
    subclass(screen.key, screen.serializer)
