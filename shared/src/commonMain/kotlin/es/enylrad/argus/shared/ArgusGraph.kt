package es.enylrad.argus.shared

import dev.zacsweers.metro.Multibinds
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.core.feature.Feature

/** What the app is made of. Each app completes it with its own graph, because not every build has the same features. */
interface ArgusGraph {
    /** Asked here, so an app that does not say its version does not compile, whatever features it has. */
    val version: AppVersion

    /** The features of this build. Taking the last one out still leaves an app. */
    @Multibinds(allowEmpty = true)
    val features: Set<Feature>
}
