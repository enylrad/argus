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
}
