package es.enylrad.argus.panel

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.shared.ArgusGraph

/** The panel, with the features of every build and the ones that only it has. */
@DependencyGraph(AppScope::class)
internal interface PanelGraph : ArgusGraph {
    /** Gradle writes the version in a file when it builds the panel. */
    @Provides
    fun version(): AppVersion {
        val file = checkNotNull(PanelGraph::class.java.getResource("/version.txt")) { "The version is missing" }
        return AppVersion(file.readText().trim())
    }
}
