plugins {
    alias(libs.plugins.argus.jvm.tests)
}

tasks.test {
    doNotTrackState("It reads the whole repository, so any change in it may break a rule")
}
