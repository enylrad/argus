package es.enylrad.argus.shared

import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.core.feature.FeatureId
import es.enylrad.argus.core.feature.Home
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.plugin.module.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The real features are in the default configuration. With one of their own, these tests do not change with them. */
@Module
@Configuration("madeup")
@ComponentScan
class MadeUpModule

@Singleton
class FeatureNobodyNames : Feature {
    override val id = FeatureId("nobody-names-me")
}

private class FruitTree(name: String, override val home: Home? = null) : Feature {
    override val id = FeatureId(name)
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

    @Test
    fun twoHomesAreRefusedByTheirNames() {
        val pear = FruitTree("pear")
        val plum = FruitTree("plum", Home { _, _ -> })
        val apple = FruitTree("apple", Home { _, _ -> })

        assertEquals(setOf(pear, plum), appWith(pear, plum).features)
        val refusal = assertFailsWith<IllegalStateException> { appWith(pear, plum, apple).features }
        assertEquals(setOf("plum", "apple"), refusal.message?.substringAfter(": ")?.split(", ")?.toSet())
    }

    private fun appWith(vararg trees: FruitTree) = koinApplication<AppWithoutFeatures> {
        modules(module { trees.forEach { tree -> single<Feature>(named(tree.id.name)) { tree } } })
    }
}
