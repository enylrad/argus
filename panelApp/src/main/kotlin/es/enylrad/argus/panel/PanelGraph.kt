package es.enylrad.argus.panel

import es.enylrad.argus.core.feature.AppVersion
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/** The panel, with the features of every build and the ones that only it has. */
@KoinApplication(modules = [PanelModule::class])
internal object PanelGraph

/** What only the panel can say. */
@Module
internal class PanelModule {
    /** Gradle writes the version in a file when it builds the panel. */
    @Singleton
    fun version(): AppVersion {
        val file = checkNotNull(PanelModule::class.java.getResource("/version.txt")) { "The version is missing" }
        return AppVersion(file.readText().trim())
    }
}
