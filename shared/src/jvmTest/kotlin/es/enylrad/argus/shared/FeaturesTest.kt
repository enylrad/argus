package es.enylrad.argus.shared

import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.plugin.module.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals

/** The real features are in the default configuration. With one of their own, these tests do not change with them. */
@Module
@Configuration("madeup")
@ComponentScan
class MadeUpModule

@Singleton
class FeatureNobodyNames : Feature {
    override val id = FeatureId("nobody-names-me")
}

@KoinApplication(configurations = ["madeup"])
internal object AnyApp

@KoinApplication(configurations = ["empty"])
internal object AppWithoutFeatures

class FeaturesTest {
    @Test
    fun aFeatureReachesTheAppWithoutBeingNamed() {
        val ids = koinApplication<AnyApp>().features.map(Feature::id)

        assertEquals(listOf(FeatureId("nobody-names-me")), ids)
    }

    @Test
    fun anAppCanHaveNoFeatures() = assertEquals(emptySet(), koinApplication<AppWithoutFeatures>().features)
}
