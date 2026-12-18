package es.enylrad.argus.buildlogic

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/** ktlint checks the code style on `check`; `ktlintFormat` fixes it. The rules live in `.editorconfig`. */
internal fun Project.configureKtlint() {
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")
    extensions.configure<KtlintExtension> {
        version.set(libs.findVersion("ktlint").get().requiredVersion)
        val generated = layout.buildDirectory.get().asFile
        filter { exclude { it.file.startsWith(generated) } }
    }
}
