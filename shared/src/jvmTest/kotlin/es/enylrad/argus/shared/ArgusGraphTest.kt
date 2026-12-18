package es.enylrad.argus.shared

import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraph
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import kotlin.test.Test
import kotlin.test.assertEquals

/** The real features are in `AppScope`. With a scope of their own, these tests do not change with them. */
private object MadeUpScope

@ContributesIntoSet(MadeUpScope::class)
class FeatureNobodyNames : Feature {
    override val id = FeatureId("nobody-names-me")
}

@DependencyGraph(MadeUpScope::class)
internal interface AnyAppGraph : ArgusGraph {
    @Provides
    fun madeUpVersion(): AppVersion = AppVersion("1.2.3")
}

private object ScopeWithoutFeatures

@DependencyGraph(ScopeWithoutFeatures::class)
internal interface EmptyGraph : ArgusGraph {
    @Provides
    fun madeUpVersion(): AppVersion = AppVersion("1.2.3")
}

class ArgusGraphTest {
    @Test
    fun aFeatureReachesTheAppWithoutBeingNamed() {
        val ids = createGraph<AnyAppGraph>().features.map(Feature::id)

        assertEquals(listOf(FeatureId("nobody-names-me")), ids)
    }

    @Test
    fun anAppCanHaveNoFeatures() = assertEquals(emptySet(), createGraph<EmptyGraph>().features)
}
