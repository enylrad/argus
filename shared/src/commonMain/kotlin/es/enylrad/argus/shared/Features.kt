package es.enylrad.argus.shared

import es.enylrad.argus.core.feature.Feature
import org.koin.core.KoinApplication

/** The features of this build, with what each one asked for. Taking the last one out still leaves an app. */
val KoinApplication.features: Set<Feature> get() = koin.getAll<Feature>().toSet()
