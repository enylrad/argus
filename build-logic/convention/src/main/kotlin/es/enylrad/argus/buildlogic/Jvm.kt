package es.enylrad.argus.buildlogic

import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** A module that only runs on the computer, compiled to the same bytecode as the rest. */
internal fun Project.configureJvm() {
    pluginManager.apply("org.jetbrains.kotlin.jvm")
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = ArgusJavaVersion
        targetCompatibility = ArgusJavaVersion
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions {
            jvmTarget.set(ArgusJvmTarget)
            jvmDefault.set(ArgusJvmDefault)
            allWarningsAsErrors.set(true)
        }
    }
}
