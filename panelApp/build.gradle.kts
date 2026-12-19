plugins {
    alias(libs.plugins.argus.desktop.application)
}

compose.desktop {
    application {
        mainClass = "es.enylrad.argus.panel.MainKt"
    }
}

dependencies {
    implementation(projects.shared)
    testImplementation(libs.kotlin.test)
}

tasks.processResources {
    val version = libs.versions.app.get()
    inputs.property("version", version)
    filesMatching("version.txt") { expand("version" to version) }
}
