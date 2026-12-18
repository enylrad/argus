package es.enylrad.argus

import android.app.Application
import dev.zacsweers.metro.createGraph
import es.enylrad.argus.core.feature.Feature

/** Keeps the features while the app lives, so turning the phone does not create them again. */
class ArgusApplication : Application() {
    val features: Set<Feature> by lazy { createGraph<AndroidGraph>().features }
}
