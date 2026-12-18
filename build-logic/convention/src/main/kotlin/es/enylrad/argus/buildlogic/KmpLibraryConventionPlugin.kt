package es.enylrad.argus.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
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
        configureKtlint()
        configureDetekt("detektMainAndroid", "detektMainJvm", "detektTestJvm")

        extensions.configure<KotlinMultiplatformExtension> {
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                namespace = modulePackage
                compileSdk { useVersionOf(libs) }
                minSdk = libs.intVersion("minSdk")
                compilerOptions {
                    jvmTarget.set(ArgusJvmTarget)
                }
            }
            jvm {
                compilerOptions {
                    jvmTarget.set(ArgusJvmTarget)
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
