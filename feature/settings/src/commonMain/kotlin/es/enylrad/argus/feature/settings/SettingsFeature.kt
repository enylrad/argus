package es.enylrad.argus.feature.settings

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.core.feature.Destinations
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import es.enylrad.argus.core.feature.screen
import es.enylrad.argus.feature.settings.resources.Res
import es.enylrad.argus.feature.settings.resources.about
import es.enylrad.argus.feature.settings.ui.About
import es.enylrad.argus.feature.settings.ui.AboutScreen

/** What can be known and chosen about the app itself. For now, only what it is. */
@ContributesIntoSet(AppScope::class)
class SettingsFeature(version: AppVersion) : Feature {
    override val id = FeatureId("settings")
    override val destinations = Destinations(
        title = Res.string.about,
        start = About,
        screens = listOf(screen<About> { _, goBack -> AboutScreen(version, onBack = goBack) }),
    )
}
