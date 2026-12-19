package es.enylrad.argus

import android.app.Application
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.core.feature.Feature
import es.enylrad.argus.shared.features
import org.koin.dsl.module
import org.koin.plugin.module.dsl.startKoin

/** Keeps the features while the app lives, so turning the phone does not create them again. */
class ArgusApplication : Application() {
    val features: Set<Feature> by lazy {
        val installed = packageManager.getPackageInfo(packageName, 0)
        val version = checkNotNull(installed.versionName) { "The version is missing" }
        startKoin<AndroidGraph> { modules(module { single { AppVersion(version) } }) }.features
    }
}
