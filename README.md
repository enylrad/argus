# Argus

An experiment with the hardware of a phone: the camera watches a face and the app says what it sees, live and on the
device. The first things it will look for are drowsiness, whether it is its owner, and an apparent age.

Kotlin Multiplatform, Android first. It is at the very beginning: there is nothing to install yet.

## Build

It needs the Android SDK (API 37.2) and a JDK 17 or later; on Windows, the one inside Android Studio is enough.

| Command | What it does |
| --- | --- |
| `./gradlew :androidApp:installDebug` | Installs the app on the connected phone |
| `./gradlew :panelApp:run` | Opens the panel on the computer |
| `./gradlew jvmTest` | Runs the tests of the shared code |

| Module | What it is |
| --- | --- |
| `androidApp` | The app for the phone |
| `panelApp` | The panel for the computer, to see on a big screen what the phone sees |
| `shared` | What both have in common |
| `build-logic` | The Gradle setup every module shares |

## License

[MIT](LICENSE)
