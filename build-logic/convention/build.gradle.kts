import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

group = "es.enylrad.argus.buildlogic"

// The plugin of Metro needs 21. Gradle always runs on a newer one: see gradle/gradle-daemon-jvm.properties.
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
        allWarningsAsErrors.set(true)
    }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.multiplatform.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.kover.gradlePlugin)
    compileOnly(libs.koin.gradlePlugin)
    compileOnly(libs.metro.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "argus.android.application"
            implementationClass = "es.enylrad.argus.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("desktopApplication") {
            id = "argus.desktop.application"
            implementationClass = "es.enylrad.argus.buildlogic.DesktopApplicationConventionPlugin"
        }
        register("jvmTests") {
            id = "argus.jvm.tests"
            implementationClass = "es.enylrad.argus.buildlogic.JvmTestsConventionPlugin"
        }
        register("kmpLibrary") {
            id = "argus.kmp.library"
            implementationClass = "es.enylrad.argus.buildlogic.KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "argus.kmp.compose"
            implementationClass = "es.enylrad.argus.buildlogic.KmpComposeConventionPlugin"
        }
        register("kmpFeature") {
            id = "argus.kmp.feature"
            implementationClass = "es.enylrad.argus.buildlogic.KmpFeatureConventionPlugin"
        }
        register("koin") {
            id = "argus.koin"
            implementationClass = "es.enylrad.argus.buildlogic.KoinConventionPlugin"
        }
        register("metro") {
            id = "argus.metro"
            implementationClass = "es.enylrad.argus.buildlogic.MetroConventionPlugin"
        }
    }
}
