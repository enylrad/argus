package es.enylrad.argus.shared

import es.enylrad.argus.core.feature.Feature
import org.koin.core.KoinApplication

/** The features of this build, with what each one asked for. Taking the last one out still leaves an app. */
val KoinApplication.features: Set<Feature> get() = koin.getAll<Feature>().toSet().also(::refuseTwoHomes)

/** A feature does not know what the others bring, so two homes are only seen here. */
private fun refuseTwoHomes(features: Set<Feature>) {
    val withHome = features.filter { it.home != null }.map { it.id.name }
    check(withHome.size <= 1) { "Only one feature can bring the home, and these do: ${withHome.joinToString()}" }
}
