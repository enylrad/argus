package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.CompileSdkSpec
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

private const val BASE_PACKAGE = "es.enylrad.argus"

/** The bytecode every module is compiled to, on the phone and on the computer. */
internal val ArgusJvmTarget = JvmTarget.JVM_17
internal val ArgusJavaVersion = JavaVersion.VERSION_17

/**
 * What an interface does by itself is not copied into each of its classes. Only code for old Java needs the copies, and
 * no test would notice a fault in one.
 */
internal val ArgusJvmDefault = JvmDefaultMode.NO_COMPATIBILITY

/** Compose draws on the computer with a native library, which recent Java versions only load when told to. */
internal const val ALLOW_NATIVE_ACCESS = "--enable-native-access=ALL-UNNAMED"

/** The `libs` catalog: convention plugins do not get generated type-safe accessors. */
internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * The package of a module, taken from its path: `:feature:panel-link` is `es.enylrad.argus.feature.panellink`.
 * Its Android namespace and its resources use it, so no module writes it by hand.
 */
internal val Project.modulePackage: String
    get() = BASE_PACKAGE + path.replace(':', '.').replace("-", "")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalArgumentException("Unknown library alias: $alias") }

internal fun VersionCatalog.intVersion(alias: String): Int = findVersion(alias)
    .orElseThrow { IllegalArgumentException("Unknown version alias: $alias") }
    .requiredVersion.toInt()

/** Compiles against the Android version of the catalog, with its minor part. */
internal fun CompileSdkSpec.useVersionOf(catalog: VersionCatalog) {
    version = release(catalog.intVersion("compileSdk")) {
        minorApiLevel = catalog.intVersion("compileSdkMinor")
    }
}
