package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Lint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * A module shared by every platform: Android, the JVM (the panel and the fast tests) and iOS.
 *
 * The iOS targets compile on any computer while nothing uses C libraries, so shared code stays portable before there is
 * an iOS app.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        // Without it nothing looks at the Android code of a shared module, not even the lint of the app.
        pluginManager.apply("com.android.lint")
        configureKtlint()
        configureDetekt("detektMainAndroid", "detektMainJvm", "detektTestJvm")
        configureKover()
        configureFaults()

        // This one is for the code of the JVM; the Android target has its own, below.
        extensions.configure<Lint> { refuseWarnings() }
        extensions.configure<KotlinMultiplatformExtension> {
            compilerOptions {
                allWarningsAsErrors.set(true)
            }
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                namespace = modulePackage
                compileSdk { useVersionOf(libs) }
                minSdk = libs.intVersion("minSdk")
                lint { refuseWarnings() }
                compilerOptions {
                    jvmTarget.set(ArgusJvmTarget)
                    jvmDefault.set(ArgusJvmDefault)
                }
            }
            jvm {
                compilerOptions {
                    jvmTarget.set(ArgusJvmTarget)
                    jvmDefault.set(ArgusJvmDefault)
                }
            }
            iosArm64()
            iosSimulatorArm64()

            sourceSets.commonTest.dependencies {
                implementation(libs.lib("kotlin-test"))
            }
        }
    }
}
