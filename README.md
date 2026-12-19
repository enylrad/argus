# Argus

An experiment with the hardware of a phone: the camera watches a face and the app says what it sees, live and on the
device. The first things it will look for are drowsiness, whether it is its owner, and an apparent age.

Kotlin Multiplatform, Android first. It is at the very beginning: there is nothing to install yet. Read
[what it is and what it does not do](docs/VISION.md), and [what comes next](docs/ROADMAP.md).

## Build

It needs the Android SDK (API 37.2) and a JDK 17 or later; on Windows, the one inside Android Studio is enough.

| Command | What it does |
| --- | --- |
| `./gradlew :androidApp:installDebug` | Installs the app on the connected phone |
| `./gradlew :panelApp:run` | Opens the panel on the computer |
| `./gradlew check` | Runs every check but the next one: tests and their coverage, style, detekt, lint, the architecture, the documents, hidden debt, and that the shared code compiles for iOS |
| `./gradlew faults` | Puts faults in the logic on purpose and names those that [no test notices](docs/WORKFLOW.md#faults-put-on-purpose) |
| `./gradlew ktlintFormat` | Fixes the style of the Kotlin code |

To change the code, turn on the git hooks once in each clone. They need [Node.js](https://nodejs.org) 24:

```shell
git config core.hooksPath .githooks
```

From then on, a commit is refused if its message or its style is wrong, and a push if any check fails. Every pull request
goes through the same checks on GitHub.

These are the modules today. [The architecture](docs/ARCHITECTURE.md) says which ones come next, and what goes in each.

| Module | What it is |
| --- | --- |
| `androidApp` | The app for the phone |
| `panelApp` | The panel for the computer, to see on a big screen what the phone sees |
| `shared` | What both have in common |
| `core/…` | What every feature needs, each thing in its module |
| `feature/…` | What Argus can do, each thing in a module that can be taken out |
| `quality` | The tests about the repository itself: its architecture, its documents and hidden debt |
| `build-logic` | The Gradle setup every module shares |
| `tooling` | The checks that are not about Kotlin, run by the git hooks, by CI and by Claude Code |

## License

[MIT](LICENSE). The lines and the points of a face are those of MediaPipe, under the
[Apache License 2.0](core/vision/LICENSE-APACHE-2.0).
