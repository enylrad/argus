import java.net.URI
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "es.enylrad.argus.trial"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "es.enylrad.argus.trial"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "trial"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures.compose = true
    // Only `release` is installed: the times of a build for debugging are not the real ones.
    buildTypes { release { signingConfig = signingConfigs.getByName("debug") } }

    // What each one may connect to is in its manifest. Everything but the connection is measured with `offline`.
    flavorDimensions += "connection"
    productFlavors {
        create("offline")
        create("online")
        create("cable")
    }
    // MediaPipe reads the model straight from the APK.
    androidResources.noCompress += "task"
}

kotlin.compilerOptions.allWarningsAsErrors = true

ktlint.version = libs.versions.ktlint

abstract class DownloadModel : DefaultTask() {
    @get:Input
    abstract val address: Property<String>

    @get:Input
    abstract val sha256: Property<String>

    @get:OutputDirectory
    abstract val folder: DirectoryProperty

    @TaskAction
    fun download() {
        val model = URI(address.get()).toURL().readBytes()
        val found = MessageDigest.getInstance("SHA-256").digest(model).joinToString("") { "%02x".format(it) }
        check(found == sha256.get()) { "${address.get()} is not the expected file: its SHA-256 is $found" }
        folder.file("face_landmarker.task").get().asFile.writeBytes(model)
    }
}

val downloadFaceModel = tasks.register<DownloadModel>("downloadFaceModel") {
    address = "https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/" +
        "face_landmarker.task"
    sha256 = "64184e229b263107bc2b804c6625db1341ff2bb731874b0bcc2fe6544e0bc9ff"
}

androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(downloadFaceModel, DownloadModel::folder)
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.mediapipe.vision)
}
