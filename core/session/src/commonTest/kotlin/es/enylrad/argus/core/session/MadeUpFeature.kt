package es.enylrad.argus.core.session

import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import es.enylrad.argus.core.feature.Insight

internal class MadeUpFeature(name: String, override val insight: Insight<*>?) : Feature {
    override val id = FeatureId(name)
}
