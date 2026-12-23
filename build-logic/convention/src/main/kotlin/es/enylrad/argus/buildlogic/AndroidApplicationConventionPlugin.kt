package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/** The Android app, which only starts what the shared modules hold. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        configureKtlint()
        configureDetekt("detektDebug", "detektDebugUnitTest")
        configureKoinGraph()
        lendPublishedBuild()

        extensions.configure<ApplicationExtension> {
            compileSdk { useVersionOf(libs) }
            defaultConfig {
                minSdk = libs.intVersion("minSdk")
                targetSdk = libs.intVersion("targetSdk")
            }
            compileOptions {
                sourceCompatibility = ArgusJavaVersion
                targetCompatibility = ArgusJavaVersion
            }
            buildFeatures.compose = true
            lint {
                refuseWarnings()
                // A resource can be declared in a module and used in another.
                checkDependencies = true
            }
        }
        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(ArgusJvmTarget)
                jvmDefault.set(ArgusJvmDefault)
                allWarningsAsErrors.set(true)
            }
        }
    }
}
