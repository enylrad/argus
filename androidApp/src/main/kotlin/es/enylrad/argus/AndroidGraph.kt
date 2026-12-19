package es.enylrad.argus

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.shared.ArgusGraph

/** The app of the phone. It is compiled for each build, with the features that build has. */
@DependencyGraph(AppScope::class)
internal interface AndroidGraph : ArgusGraph {
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides version: AppVersion): AndroidGraph
    }
}
