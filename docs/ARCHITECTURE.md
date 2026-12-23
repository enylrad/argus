# Architecture

How Argus is built and where each thing goes. The reasons, and what was discarded, are in the
[decisions](adr/README.md).

**This is the approved design, not what exists.** Today there are `androidApp`, `panelApp`, `shared`, `quality`,
`build-logic`, `tooling`, and what the folders `core/` and `feature/` hold. As each contract is written, the code
becomes the truth and this page keeps only what the code cannot say.

## The idea

Everything Argus may learn to do fits in one of three places: a source, a detector or an output.

```
SOURCES            SESSION (core)                    DETECTORS (features)       OUTPUTS
phone camera ──┐                                     ┌ asleep? ────┐            ┌ phone: camera with lines
drawn face ────┼─► observation ─► single session ───►┼ is it me? ──┼─► reading ─►┼ panel: the same, and charts
(board, watch) ┘   one per image                     └ how old? ───┘            └ (light, buzzer…)
```

An **observation** is numbers: how open the eyes and the mouth are, where the head points and the 478 landmarks of the
face. A **reading** is what a detector concludes from them. Until they are code, the whole contracts of phase 2 are in
[its spec](features/live.md#contracts).

```kotlin
/** Where what is seen comes from: the camera, a drawn face, the cable, a recording. */
interface ObservationSource { fun sights(rhythm: StateFlow<Rhythm>): Flow<Sight> }

/** Follows the face. There is a new one each time the source is turned on, so it can remember. */
fun interface Detector<out Reading : Any> { fun read(observation: FaceObservation): Reading }

/** One number worth watching. Declaring it is enough to list it, plot it, record it and export it. */
class Measure<in Reading : Any>(val id: MeasureId, /* name, unit, range */ val number: (Reading) -> Float?)
```

These wait for the phase that needs them:

```kotlin
/** One number of a measure, with its own time. Charts, recordings and the CSV are made of them. */
data class Measurement(val measure: MeasureId, val time: Duration, val number: Float)

/** Where non-face measures come from: phone sensors, performance, a watch. */
interface MeasureSource { fun measurements(): Flow<Measurement> }

/** A detector that also needs the pixels of the face. The crop lives only in memory, so a recording has none. */
interface FaceCropDetector<out Reading : Any> {
    fun readings(observations: Flow<FaceObservation>, crops: Flow<FaceCrop>): Flow<Reading>
}

/** Where results go besides the screen: the panel, a sound, a light. */
interface SessionOutput { suspend fun deliver(updates: Flow<SessionUpdate>) }
```

**What a feature brings is said by `Feature`**, in
[`core/feature`](../core/feature/src/commonMain/kotlin/es/enylrad/argus/core/feature/Feature.kt). Today, its screens.
The other parts are added when something uses them, and what a feature does not bring stays null:

| Part | Phase | What it waits for |
| --- | --- | --- |
| `insight`: its detector, its card, its overlays and its measures | 2 | `FaceObservation`, in `core/vision` |
| `home` | 2 | The live screen, the one the app opens with |
| `measureSource`, `output` | 3 | The numbers of the phone, and the panel that gets the results |
| `settings` | 4 | Something to adjust: the alert |
| `cropDetector` | 5 | A model that needs the pixels of the face |

- **The time travels inside each observation and measurement** ([ADR 0002](adr/0002-numbers-with-their-own-time.md)).
  Tests do not wait, and a recording gives the same result at any speed.
- **Non-face measures enter through `MeasureSource`.** Phone sensors, performance numbers and future devices emit timed
  `Measurement` values directly without pretending to be a `FaceObservation`.
- **Identity and age also ask for a crop of the face.** It enters through `FaceCropDetector`, lives only in the memory
  of the phone, and is absent when repeating a recording.
- **The camera belongs to the session, not to a screen** ([ADR 0004](adr/0004-the-session-owns-the-camera.md)). Watching
  in the background will be one more module.
- **The image does not go through the session.** The source shows it and the lines go over it
  ([ADR 0009](adr/0009-the-lines-are-drawn-over-the-live-image.md)).
- **A detector answers image by image** ([ADR 0010](adr/0010-a-detector-answers-image-by-image.md)), without flows or
  coroutines.

## The modules

```
androidApp/          the app of the phone: start, permissions, icon and signature
panelApp/            the panel for Windows
shared/              joins the pieces: the list of features, navigation and theme
core/vision          what is seen: FaceObservation and its calculations, in plain Kotlin
core/camera          CameraX and MediaPipe; only Android for now
core/session         WatchSession: turns the source on and off and hands out what is seen; ObservationSource
core/feature         the Feature contract
core/telemetry       the messages between phone and panel (numbers and image) and the format of the recordings
core/designsystem    colors, sizes, components and charts
core/testing         the drawn face and the stand-ins for tests
feature/live         the live camera with the lines and the data, on the phone and on the panel
feature/device       temperature, battery, memory and sensors of the phone
feature/panel-link   the connection with the panel; not in the published build
feature/…            drowsiness, identity, age, settings
quality/             tests of the architecture, the documents and hidden debt
build-logic/         the Gradle setup every module shares
tooling/             the checks that are not about Kotlin
```

Every shared module compiles for Android, for the JVM (the panel and the fast tests) and for iOS. `core/camera` is only
for Android, with a convention plugin of its own, and only `androidApp` uses it. `core/inference` and `core/storage` are
born in phase 5, when something needs them.

**Where a feature is listed.** In `shared/build.gradle.kts`, one line each: `api(projects.feature.<name>)`. No code
names it. The feature announces itself: its manifest is a `@Singleton`, and beside it a class marked with `@Module`,
`@Configuration` and `@ComponentScan` lets Koin find it and put it in the graph of each app, `AndroidGraph` and
`PanelGraph`. The first one is compiled for each build, so a feature that only some have is listed there instead:
`feature/panel-link`, with `debugImplementation` and `labImplementation` in `androidApp` and `implementation` in
`panelApp`, never enters `shared` or the published build.

The build refuses a feature that would not reach the graph: one that lacks any of the four annotations, or one listed
with `implementation` in `shared`, where the apps cannot see it.

## Who may use what

The tests of `quality/` watch each rule, and each has an example that breaks it to prove that it fires.

1. A feature does not import another one, except its `contract/`.
2. The core does not import features, and has no word of drowsiness, identity or age.
3. `model/` does not know Compose, Android or the network.
4. Only `core/camera` uses CameraX and MediaPipe. Only `core/designsystem` uses Material 3, raw colors and raw sizes.
   The drawn face, in `core/testing`, is the only thing with colors of its own.
5. The image can only leave the phone through `feature/panel-link`, which is not in the published build. That build has
   no Internet permission either, and until the panel exists none has it. The permissions and the services of each build
   are a closed list: a library that adds one is refused.
6. Only the apps and `shared` ask Koin for anything. A feature and the core use its annotations, and what they need
   arrives in their constructors.

**The core closes at the end of phase 3.** From then on it only changes in `core/*` branches, with an ADR if its
interface changes.

## A feature

| Folder | Holds |
| --- | --- |
| `model/` | Its rules, in pure Kotlin: what it concludes and from what |
| `data/` | What it reads or keeps |
| `ui/` | Its card, its overlay, its screens and its settings |
| `contract/` | What others may use, only if somebody needs it |

Beside them are its manifest, the `Feature` it hands to the app graph, and its Koin module. Folders appear when there is
something to put in them. Everything outside those two and `contract/` stays `internal` by default so the compiler
blocks unintended coupling before `quality/` even runs; if a feature's contract later slows down builds, extract it to
`:feature:<name>:contract`.

Its `build.gradle.kts` only applies `argus.kmp.feature`, which brings the contract, the design system and Koin.

| Need | Where it goes |
| --- | --- |
| A new number to watch | A `Measure` in the manifest. The list, the charts, the recordings and the CSV take it from there |
| A conclusion about the face | The detector of a feature |
| Something drawn over the camera | The overlay of the feature that concludes it |
| A new camera or device | A source or an output; the rest does not notice |
| A color, a spacing or a timing | `core/designsystem` |
| A stand-in for a test | `core/testing` |

## The phone and the panel

Both are made from the same features: the lines and the cards are the same code, and repeating a recording runs the
same logic.

- **The connection.** The panel listens only inside the computer, and the phone reaches it through the USB cable
  (`adb reverse`). Nothing is open on the network.
- **The messages.** The phone sends the numbers and the compressed image. Each image carries its time, so on the panel
  the lines fall on the very image they came from. The video can be turned off.
- **The recordings.** Numbers, made on the panel or on the phone, and always opened on the panel.

| Build | For | Speed | Panel | Internet permission |
| --- | --- | --- | --- | --- |
| `debug` | Developing | Slower | Yes | From phase 3, the cable needs it |
| `lab` | Measuring | As published | Yes | From phase 3, the cable needs it |
| `release` | Anybody | As published | No | No |

## Technology

Versions chosen on 2026-12-18. Once a piece is in `gradle/libs.versions.toml`, that file rules.

| Piece | Choice | Why |
| --- | --- | --- |
| Face and eyes | MediaPipe Face Landmarker 1.5.0 | One model gives the landmarks, the gestures and where the head points ([ADR 0005](adr/0005-mediapipe-for-the-face.md)) |
| Camera | CameraX 1.7.0 | It drops the images that arrive late and is drawn inside Compose |
| Identity and age | LiteRT | It comes with MediaPipe and runs on the CPU, the GPU or the NPU |
| Joining the pieces | Koin 4.2.2 and its compiler plugin 1.3.0-Beta1 | A missing dependency does not compile ([ADR 0008](adr/0008-koin-joins-the-pieces.md)) |
| Navigation | Navigation 3, 1.2.0 | Each feature brings its screens. [Outside Android](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html) each destination needs its serializer |
| Panel | Compose for desktop 1.13.0 and Ktor 3.6.3 | The computer listens and the phones connect, also an iPhone one day |
| Base | Kotlin 2.5.0, AGP 9.4.1 and Gradle 9.6.0 | The newest set [Kotlin documents](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html). If a piece does not fit, Kotlin 2.4.21 |

## Known risks

| Risk | What contains it |
| --- | --- |
| Young tools: detekt 2 (alpha), Konsist for the architecture tests (beta), Kotlin's check of public interfaces (experimental) | They live in `build-logic` and `quality`: they can be replaced without touching the app |
| MediaPipe sends statistics of use | The service that gives them a destination is removed from every build: compared with an app that sends them, [nothing goes out](research/live-checks.md#the-statistics-of-mediapipe) |
| The lines arrive later than the image | At 640×480 they are [one image late](research/vision-trial.md#speed), and the owner [chose it so](adr/0009-the-lines-are-drawn-over-the-live-image.md) |
| MediaPipe breaks when the app is shrunk | Three rules and a library left out, found by [trying it](research/live-checks.md#the-shrunk-app). `lab` is shrunk like the published build, and is used in each phase |
| The core grows until everything depends on it | The second rule, and closing it at the end of phase 3 |
