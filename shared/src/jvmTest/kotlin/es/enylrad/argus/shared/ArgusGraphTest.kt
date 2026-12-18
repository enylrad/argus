package es.enylrad.argus.shared

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.createGraph
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@ContributesIntoSet(AppScope::class)
class FeatureNobodyNames : Feature {
    override val id = FeatureId("nobody-names-me")
}

@DependencyGraph(AppScope::class)
internal interface AnyAppGraph : ArgusGraph

private object ScopeWithoutFeatures

@DependencyGraph(ScopeWithoutFeatures::class)
internal interface EmptyGraph : ArgusGraph

class ArgusGraphTest {
    @Test
    fun aFeatureReachesTheAppWithoutBeingNamed() {
        val ids = createGraph<AnyAppGraph>().features.map(Feature::id)

        assertContains(ids, FeatureId("nobody-names-me"))
    }

    @Test
    fun anAppCanHaveNoFeatures() = assertEquals(emptySet(), createGraph<EmptyGraph>().features)
}
