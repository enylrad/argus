plugins {
    alias(libs.plugins.argus.jvm.tests)
}

val publishedBuild = configurations.dependencyScope("publishedBuild")
val publishedBuildFiles = configurations.resolvable("publishedBuildFiles") { extendsFrom(publishedBuild.get()) }

dependencies {
    publishedBuild(project(path = ":androidApp", configuration = "publishedBuild"))
    testImplementation(libs.konsist)
}

tasks.processTestResources {
    from(publishedBuildFiles) { into("published-build") }
}
tasks.test {
    doNotTrackState("It reads the whole repository, so any change in it may break a rule")
}
