package es.enylrad.argus.core.feature

import androidx.navigation3.runtime.NavKey
import es.enylrad.argus.core.feature.resources.Res
import es.enylrad.argus.core.feature.resources.made_up
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

@Serializable
private data object First : NavKey

@Serializable
private data object Second : NavKey

class FeatureTest {
    @Test
    fun whatAFeatureDoesNotBringIsNull() {
        val feature = object : Feature {
            override val id = FeatureId("made-up")
        }

        assertNull(feature.destinations)
        assertNull(feature.insight)
        assertNull(feature.home)
    }

    @Test
    fun theWayInOpensOneOfItsOwnScreens() {
        fun openingWith(start: NavKey) = Destinations(Res.string.made_up, start, listOf(screen<First> { _, _ -> }))

        openingWith(First)
        assertFailsWith<IllegalArgumentException> { openingWith(Second) }
    }
}
