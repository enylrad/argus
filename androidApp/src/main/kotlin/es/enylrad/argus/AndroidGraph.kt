package es.enylrad.argus

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import es.enylrad.argus.shared.ArgusGraph

/** The app of the phone. It is compiled for each build, with the features that build has. */
@DependencyGraph(AppScope::class)
internal interface AndroidGraph : ArgusGraph
