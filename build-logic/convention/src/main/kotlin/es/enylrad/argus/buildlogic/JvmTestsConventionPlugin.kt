package es.enylrad.argus.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/** A module that holds nothing but tests, about the repository instead of about the code of one module. */
class JvmTestsConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureJvm()
        configureKtlint()
        configureDetekt("detektTest")

        dependencies {
            add("testImplementation", libs.lib("kotlin-test"))
        }
        // The message says what to fix, and the git hooks run Gradle with --quiet, which would leave it in a report.
        tasks.withType<Test>().configureEach {
            for (logging in listOf(testLogging, testLogging.quiet)) {
                logging.events(TestLogEvent.FAILED)
                logging.exceptionFormat = TestExceptionFormat.FULL
                logging.showStackTraces = false
            }
        }
    }
}
