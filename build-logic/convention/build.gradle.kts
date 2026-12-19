import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask

plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

group = "es.enylrad.argus.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

ktlint {
    version.set(libs.versions.ktlint)
}

// After a failure it looks at everything again, as in the modules (`Ktlint.kt`).
tasks.withType<KtLintCheckTask>().configureEach {
    val reports = layout.buildDirectory.dir("reports/ktlint").get().asFileTree.matching { include("*Check/*.txt") }
    outputs.upToDateWhen { reports.none { it.length() > 0 } }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.multiplatform.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.kover.gradlePlugin)
    compileOnly(libs.koin.gradlePlugin)
    implementation(libs.asm.tree)

    // The one of the Kotlin that Gradle brings, which compiles this.
    testImplementation(kotlin("test"))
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
    }
}
