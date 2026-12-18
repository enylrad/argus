package es.enylrad.argus.panel

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import es.enylrad.argus.shared.ArgusGraph

/** The panel, with the features of every build and the ones that only it has. */
@DependencyGraph(AppScope::class)
internal interface PanelGraph : ArgusGraph
