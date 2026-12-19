package es.enylrad.argus

import android.app.Application
import dev.zacsweers.metro.createGraphFactory
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.core.feature.Feature

/** Keeps the features while the app lives, so turning the phone does not create them again. */
class ArgusApplication : Application() {
    val features: Set<Feature> by lazy {
        val installed = packageManager.getPackageInfo(packageName, 0)
        val version = checkNotNull(installed.versionName) { "The version is missing" }
        createGraphFactory<AndroidGraph.Factory>().create(AppVersion(version)).features
    }
}
