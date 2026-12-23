# Live screen, and the core under it

Status: in progress · Modules: `feature/live`, `core/vision`, `core/session`, `core/camera`, `core/testing`,
`core/designsystem` and the new parts of `core/feature`

## Goal

Opening Argus and seeing oneself with the lines over the face, reading whether it sees somebody and how their eyes are,
and reaching every number behind that. Underneath, a core to which drowsiness, identity and age can be added without
touching it.

## Cases

**What is seen**

1. The app opens on the live image with the lines over the face. Below: "I see you", how the eyes are, the distance and
   the turn.
2. Closing both eyes says "Eyes closed" with the first image that shows it, and counts the seconds. Opening them says
   "Eyes open".
3. Without a face, the lines go away with the first image. What is read waits for one second without it, so a bad image
   does not make it flicker: then it says "I can't see anybody" and the numbers become "–".
4. With several faces it follows one until it leaves. It does not say that there are more.
5. With the head turned more than some 50° or tilted more than 40°, it says "I can't see your eyes well". The openness
   and the gaze become "–", and the counts of the eyes wait. Past some 60° the face is lost: case 3.
6. Clear glasses change nothing. Behind sunglasses the eyes are always open, and looking down is seen as closing them.
   Both are known and nothing is done about them here: they are the business of phase 4.
7. With little light the camera gives fewer images and the rest goes on. Without a face and with less than 5% of light:
   "It is too dark to see".
8. Two seconds with less than 1% of light: "I only see black". Something covers the camera, or the switch of Android
   that blocks it is on.

**The camera**

9. The first time, it says what the camera is for, and Android asks when its button is pressed. After a "no" the same
   screen stays. When Android does not let it ask again, the button opens the settings of the app.
10. A permission given only once, or taken away later, takes back to case 9.
11. Another app has the camera, from before or from now on: it says so, and goes on by itself when it is free, with the
    counts at zero.
12. There is no camera, whoever manages the phone has blocked it, or it fails. It says which. After a fault, "Try
    again".
13. Leaving the app turns the camera off at once, and coming back turns it on. Going out and in quickly leaves neither
    two on nor none. Opening another screen, such as About, is leaving.
14. Two that watch at a time share one camera. It goes off with the last one.
15. With every overlay off, 15 images per second are analyzed. The live image is as smooth as before.
16. If the processor that was asked for does not work, as the GPU on the emulator, the CPU takes its place.
17. While there is a face the screen of the phone stays on, and one more minute. Then it goes off as in any other app.
18. The thumbnail of the recent apps never shows the camera.

**The screen**

19. "Data" makes the camera small, without a blink, and puts the list below. "Close", going back and Escape undo it, and
    so does anything that stops the camera.
20. Turning the phone keeps the image upright and puts the list beside it. The camera stays on and no count is lost. A
    split screen is the same.
21. With the text at double size, or on a small phone, everything is reached by scrolling.
22. Everything works with a keyboard. A screen reader hears the answer when it changes, at most every three seconds, and
    never each number.
23. Taking `feature/live` out leaves an app that opens with a button for each feature, as today.

**Out of scope:** choosing the camera, the resolution or the processor from the app, and real data on the panel (phase
3; until then it shows the drawn face); remembering the overlays after closing the app; watching in the background.

## Data

Each one is null, and is shown as "–", when it cannot be said. "Drawn" means checked with
[drawn faces](../research/live-checks.md); "not measured" is what it says.

| Measure | Unit and range | How it is obtained | How wrong it can be |
| --- | --- | --- | --- |
| Left eye, right eye | 0 to 1 | [Openness](#corevision) | Drawn: open from 0.74, closed up to 0.26 |
| Blinks | 0 to 60 /min | Closures of less than 500 ms in the last minute, for each minute in which the eyes could be measured. Null until they have been measured for 10 seconds | 10% missed with 15 images per second |
| Length of a blink | 0 to 500 ms | Mean of the last 10 | One image: 33 ms, and up to 111 with 15 per second |
| Closed, last minute | 0 to 100 % | Share of the time the eyes could be measured | Not measured |
| Longest closure | 0 to 10 s | The longest since the camera was turned on | One image |
| Gaze aside, gaze up | −1 to 1 | The gestures `eyeLook…`. Positive to their left, and up | It is not an angle. Drawn: 0.5 to 0.6 looking fully aside, 0.3 up or down |
| Turn | −90 to 90° | The pose of the head. Positive to their left | Drawn: 6° up to 40, 8° at 60 |
| Tilt | −90 to 90° | The same. Positive with the chin up | Drawn: up to 7° too low |
| Lean | −90 to 90° | The same. Positive to their left shoulder | Drawn: half a degree, facing the phone |
| Distance | 0 to 200 cm | [From the lens to the eyes](#corevision) | Drawn, from 25 to 100 cm: 3%; 9% with the chin up or the head on a shoulder; 14% turned 60° |
| Movement | 0 to 120 °/s | √(turn² + tilt² + lean²) of what they change between two images, for each second: mean of the last one | Not measured |
| Open mouth, smile, raised eyebrows, narrowed eyes | 0 to 1 | `jawOpen`; `mouthSmile`, `browOuterUp` and `eyeSquint`, mean of both sides | Wide open, the mouth of the owner gave 0.64, and their smile 0.75. The other two, not measured |
| Talking | 0 or 1 | The mouth opened and closed three times in two seconds, 0.05 or more each | Not measured |
| The other gestures | 0 to 1 | As MediaPipe gives them | Not measured |
| Light | 0 to 100 % | Mean brightness of the box of the face. Without one, of a box in the middle, half as wide and half as high as the image | – |
| Sharpness | 0 to 100 % | In the same box, `v / (v + 100)`, where `v` is the variance of its Laplacian: four times each point less the four beside it | It only compares images |
| Exposure, ISO | 0 to 100 ms, 0 to 6400 | What the camera says of that image | – |
| Resolution | 0 to 2000 px | The short side of the analyzed image | – |

MediaPipe gives 52 gestures, and one of them, `_neutral`, is not a movement: 51 remain.

**About the person:** nothing is stored. The counts live in memory while the camera is on, and start again with it.

## Screens

The [approved sketch](../design/README.md), in light and in dark, settles colors, sizes and places. What it does not
say:

- **Tall** (higher than wide): the camera as wide as the screen, never higher than 60% of it, with the whole image of
  the camera. With the data, 162 dp wide and the answer beside it. **Wide:** the camera at one side and everything else
  at the other, always open, without "Data" or "Close". It is the one of the panel.
- **The ways in** to the other features, such as "About", go below the list and, as in the sketch, under what stops the
  camera.
- **The cards of every insight** go below the image, one under another, and small beside it when the data is open. "I
  see you", with the distance and the turn, is the card of this feature. The large number of the turn has no sign: its
  name says the side from 3° on.
- The lines, the answer and the two large numbers change with each image, and the list four times per second.
- **What stops the camera** (cases 8 to 12) leaves only its card, as in the sketch: a title, what to do and, at most,
  one button. On a wide window, in the place of the camera. The live image stays under it, covered, so the camera does
  not start again when the card goes.
- **While the camera turns on**, its place is dark. After one second it says so. The list is there, with "–".

| | English | Spanish |
| --- | --- | --- |
| Turn | Turn / Turned to the left / Turned to the right | Giro / Giro a la izquierda / Giro a la derecha |
| Turning on | Turning the camera on | Encendiendo la cámara |
| Case 3 | I can't see anybody · Get in front of the camera | No veo a nadie · Ponte delante de la cámara |
| Case 5 | I see you · I can't see your eyes well | Te veo · No te veo bien los ojos |
| Case 7 | It is too dark to see · Turn on a light | Está demasiado oscuro · Enciende una luz |
| Case 8 | I only see black · Look whether something covers the camera, or Android is blocking it | Solo veo negro · Mira si algo tapa la cámara o si Android la tiene bloqueada |
| Case 9 | Argus needs the camera · It watches your face to say what it sees. Everything is analyzed on the phone, and no image is ever stored. · Let it use the camera | Argus necesita la cámara · Mira tu cara para decir lo que ve. Todo se analiza en el teléfono y nunca se guarda ninguna imagen. · Dejar usar la cámara |
| Case 11 | Another app is using the camera · Argus goes on when it is free | Otra app está usando la cámara · Argus seguirá cuando quede libre |
| Case 12 | This phone has no camera / The camera is blocked on this phone / The camera has failed · Try again | Este teléfono no tiene cámara / La cámara está bloqueada en este teléfono / La cámara ha fallado · Probar otra vez |

## Contracts

What each module offers. Names can improve while building; what they promise cannot without changing this page.

### core/vision

Plain Kotlin: no Compose and no Android. Left and right are always those of the person.

```kotlin
/** What is measured in one image. Only numbers, with the time the image was taken. */
class FaceObservation(val time: Duration, val image: ImageFacts, val face: Face?)

/** How the image was, to know whether the detection fails or the light does. [isMirror] says how it is shown. */
data class ImageFacts(
    val width: Int, val height: Int, val isMirror: Boolean,
    val light: Float, val sharpness: Float, val exposure: Duration?, val iso: Int?,
)

/** Besides these, how open the mouth is and, if the eyes can be measured, how open each one is and where they look. */
class Face(val landmarks: Landmarks, val gestures: Gestures, val head: Head)
class Head(val turn: Float, val tilt: Float, val lean: Float, val distance: Float)
```

- **The time** counts from a moment that only its source knows: only the difference between two says something.
- **Landmarks** go from 0 to 1 over the analyzed image, held upright and not mirrored. Their `z` has the scale of `x`.
- **`faceOf(…)` builds a `Face` from what MediaPipe gives**, as plain arrays: 478 × 3 landmarks, the 52 gestures, the
  pose (16 numbers, column by column) and the `Lens`: the size of the image and the focal length in pixels of that
  image. Without landmarks there is no face, and it gives null; with more or fewer of them, or of the gestures, it
  fails. All the calculations are here, where a test does not need a phone.
- **The light and the sharpness** are calculated here too, by `clarityOf(…)`, from the brightness of each point:
  `0.299 R + 0.587 G + 0.114 B`, from 0 to 255. Each one is asked for where it is, and only once, so no copy of the
  image is made. Both go from 0 to 1, and are shown as a percentage. What a face has out of the image does not count,
  and the points at the edge of the box have no Laplacian, because they lack one beside them.

| | Calculation |
| --- | --- |
| Turn | `atan2(pose[8], pose[10])` |
| Tilt | `asin(pose[9] / length of pose[8..10])` |
| Lean | `atan2(-pose[1], pose[5])` |
| Distance, cm | `-pose[14] × focal / supposed − (2.62 × pose[6] + 3.47 × pose[10])`, where `supposed = height / 2 / tan(31.5°)`. MediaPipe measures to the middle of the head and supposes a lens of 63°; the eyes of its average face are there |
| Openness of an eye | `height / width / 0.35`, at most 1. The height is the mean of two pairs of points of the lids, flat; the width, between the corners, counts `z`. Left: 385–380, 387–373, 263–362. Right: 160–144, 158–153, 33–133. `x` and `z` are multiplied by the width of the image, and `y` by its height |
| Openness of the mouth | `jawOpen` |
| Gaze aside | Half of `lookOutLeft − lookInLeft + lookInRight − lookOutRight` |
| Gaze up | Half of `lookUpLeft + lookUpRight − lookDownLeft − lookDownRight` |
| The eyes can be measured | Turned 44° at most, which is how MediaPipe measures 50, and tilted 40° at most |

- **The lines** are data of this module: the contour (oval, eyebrows, eyes, nose and lips) and the mesh, of 1,322 lines
  without repeating any. They are copied from MediaPipe with its license, Apache 2.0. The nose comes from its version of
  [Python](https://github.com/google-ai-edge/mediapipe/blob/v1.5.0/mediapipe/tasks/python/vision/face_landmarker.py),
  `FACE_LANDMARKS_NOSE`, because the one of Android lacks it. An iris is a circle around 468 (right) or 473 (left), with
  the distance to the point two places later as its radius.

### core/feature

```kotlin
/** Follows the face. There is a new one each time the source is turned on, so it can remember. */
fun interface Detector<out Reading : Any> {
    /** What can be said after this image. It is called once for each one, in order, and has to be quick. */
    fun read(observation: FaceObservation): Reading
}

/** What a feature follows in the face, and what is shown of it. */
class Insight<Reading : Any>(
    val detector: () -> Detector<Reading>,
    val card: (@Composable (reading: Reading, isSmall: Boolean) -> Unit)? = null,
    val overlays: List<Overlay<Reading>> = emptyList(),
    val measures: List<MeasureGroup<Reading>> = emptyList(),
)

/** One number worth watching. Declaring it is enough to list it, plot it, record it and export it. */
class Measure<in Reading : Any>(
    val id: MeasureId, val name: StringResource, val unit: MeasureUnit, val range: ClosedFloatingPointRange<Float>,
    val number: (Reading) -> Float?,
)

/** In what a measure is counted: its symbol, empty when it has none, and how many decimals are worth reading. */
class MeasureUnit(val symbol: String, val decimals: Int) {
    /** A number as it is read, such as `42 cm` or `0.93`, or a dash when it is null. */
    fun textOf(number: Float?, decimalPoint: String): String
}

/** What separates the decimals of a number in the language of the texts: a point in English, a comma in Spanish. */
@Composable fun decimalPoint(): String

/** Something drawn over the live image, that can be turned on and off. */
class Overlay<in Reading : Any>(
    val id: OverlayId, val name: StringResource, val isOnAtFirst: Boolean,
    val draw: OverlayScope.(face: Face, reading: Reading) -> Unit,
)

/** Draws over the live image, with its size and its mirror already counted. */
interface OverlayScope : DrawScope {
    fun placeOf(landmark: Landmark): Offset

    /** Where the left of the person is on the screen: −1 is to the left, as in a mirror, and 1 to the right. */
    val left: Float

    /** Writes a number at one side of a point, with a letter and an edge that can be read over a camera. */
    fun write(number: Float, unit: MeasureUnit, beside: Offset, side: Float)
}

/** The screen the app opens with. It gets the ways in to the other features, and opens their screens and its own. */
class Home(val content: @Composable (ways: List<Destinations>, open: (NavKey) -> Unit) -> Unit)
```

- `Feature` gains `insight` and `home`, both null by default. Two features with a `home` are a mistake, refused at the
  start. Without one, `shared` keeps its list of buttons.
- `MeasureGroup` is a title and its measures. A `MeasureId` is written in recordings, so it never changes: `eyes.left`.
- `MeasureUnit` knows its symbol and its decimals, and writes a number as the sketch does: `42 cm`, `−3°`, `0.93`, or
  `–` when it cannot be said. The decimal point is the one of the language of the texts, and arrives from outside: an
  overlay writes numbers too, and is not a composable.
- The color of the lines stays green until a detector can say something better: that part of the contract comes with
  phase 4.

### core/session

```kotlin
/** Where what is seen comes from: the camera, a drawn face, the cable, a recording. */
interface ObservationSource {
    /**
     * What it sees, image by image, or why it cannot. It is on while somebody collects it, shown or not. Everything is
     * closed before the collection ends, because after that it can be turned on again.
     */
    fun sights(rhythm: StateFlow<Rhythm>): Flow<Sight>

    /** Shows what it sees, whole, and as in a mirror when [ImageFacts.isMirror]. A recording has nothing to show. */
    @Composable fun LiveImage(modifier: Modifier) = Unit
}

sealed interface Sight {
    class Seen(val observation: FaceObservation) : Sight
    class Blocked(val why: Blocker) : Sight
}
enum class Blocker { NoPermission, NoCamera, InUse, Disabled, Broken }
enum class Rhythm { EveryImage, Saving }

/** Says which images are analyzed with a rhythm. A source has a new one each time it is turned on. */
class RhythmKeeper(rhythm: StateFlow<Rhythm>) {
    /** It is asked once for each image, in order. */
    fun takes(time: Duration): Boolean
}

/** Turns the source on and off and hands out what is seen. There is only one. */
class WatchSession(
    source: ObservationSource,
    access: CameraAccess,
    features: List<Feature>,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
) {
    /** Everything that is followed, also while there are no images. */
    val insights: List<Insight<*>>

    /** The source is on while somebody collects this, and goes off as soon as the last one leaves. */
    fun watch(rhythm: StateFlow<Rhythm>): Flow<SessionUpdate>
    @Composable fun LiveImage(modifier: Modifier)
    fun askForCamera()
    fun tryAgain()
}

sealed interface SessionUpdate {
    data object Starting : SessionUpdate
    class Blocked(val why: Blocker) : SessionUpdate
    class Watching(val observation: FaceObservation, val conclusions: List<Conclusion<*>>) : SessionUpdate
}

/** What an insight says of one image. It shows its card, draws its overlays and gives its numbers by itself. */
class Conclusion<Reading : Any>(val insight: Insight<Reading>, val reading: Reading) {
    @Composable fun Card(isSmall: Boolean)
    fun draw(scope: OverlayScope, face: Face, on: Set<OverlayId>)
    fun numbers(): Map<MeasureId, Float?>
}

/** Whether the camera can be used, and how to ask for it. Each app gives its own. */
interface CameraAccess {
    val isAllowed: StateFlow<Boolean>

    /** Shows the question of Android or, when it no longer can, the settings of the app. */
    fun ask()
}
```

- **`watch` is the whole session.** Several share one source, at the rhythm of whoever asks for more. Changing the
  rhythm does not turn it off. Whoever arrives first gets `Starting`, never something from before; whoever arrives
  later, the last update at once.
- **Nobody waits for the screen.** Whoever is late misses updates and gets the newest, without holding back the
  detectors or the others. What cannot miss any, such as a recording, will be an output, in phase 3.
- **Off means off:** nothing is kept, not even for a moment, and turning it on again waits for the former to close.
- **Without permission the source stays off**, and the session says `Blocked(NoPermission)`. Giving it turns the source
  on, and taking it away turns it off. `tryAgain` turns it off and on, whatever it was doing.
- Each image goes through every detector, in order and away from the thread of the screen. An image whose time is not
  later than the last one is dropped. After any `Blocked` the detectors are new and the last time is forgotten, so the
  time without images is not taken for closed eyes.
- **A detector that fails closes the app:** it is a fault, and it is not hidden. `watch` throws it to everybody who
  watches, and with that the source goes off.
- **The insights go in the order of the ids of their features.** Koin promises none, and the cards must not move from
  one build to the next.
- **Two measures, or two overlays, with the same id are refused at the start**, also in the same insight, and the error
  names the id. A recording could not tell one from the other.
- Koin creates `WatchSession` with every feature, and `feature/live` needs it, so it asks for `Lazy<WatchSession>`. Each
  app gives the source and the access, so `shared` has to let them see this module. It enters the graph with number 9,
  which has the first source: Koin does not compile while something is missing.
- **`Saving`** chooses by time, not one of every two. An image is analyzed when its time reaches the next one due, and
  then the next is due 1/15 of a second after that, or now if it is already late. It gives 15 exact with a camera of 18,
  20, 25 or 30 per second, and all of them with one of fewer than 15. The time goes on also while every image is asked
  for. Each source uses `RhythmKeeper`, so all of them do the same.

### core/camera

Only for Android, so it has a convention plugin of its own, `argus.android.library`, and only `androidApp` uses it.

- **CameraX** gives two streams of the front camera, or the back one if there is no other, both 4:3 and upright:
  1280×960 for the screen and 640×480 in RGBA to analyze, keeping only the latest. Both get the rotation of the screen
  (`targetRotation`) each time it turns, because the activity is not created again. `isAutoRotationEnabled` stays off:
  it follows how the phone is held, and only the analyzed images obey it.
- **The stream of the screen is asked for only while `LiveImage` is shown.** CameraX gives no image at all until every
  stream has where to go, and leaves out a `Preview` without a `SurfaceProvider`. Adding it or taking it away stops the
  camera for a moment, so the screen never takes it away while the camera is on.
- **The steadying is turned off** in both: `CONTROL_VIDEO_STABILIZATION_MODE_OFF`. It comes on by itself, and with it
  the distance falls short by 13 to 15%.
- **`LiveImage`** is `CameraXViewfinder`, of `camera-compose`, with `EMBEDDED` and `ContentScale.Fit`. The other way
  draws behind the window, where round corners and changes of size do not follow. In 1.7.0 it can look stretched for an
  instant while the screen turns: [1.8.0 fixes it](https://developer.android.com/jetpack/androidx/releases/camera), and
  it is still an alpha.
- **The focal length** is `LENS_INTRINSIC_CALIBRATION[0]` or, without it, the focal length in millimeters by the width
  of the pixel array, divided by the one of the sensor. In the image: by `sensorToBufferTransformMatrix.mapRadius(1f)`.
- **MediaPipe** in `VIDEO` mode, with one face (with more it stops smoothing them), gestures and pose, on the CPU. It is
  created, used and closed on one thread. The model is handed over in memory, in a direct buffer. Without a face, the
  gestures and the pose come as empty `Optional`s. If the GPU is asked for and fails, at the start or later, the CPU
  takes its place and it is logged.
- **Exposure and ISO** come from the result of the capture with the same time as the image.
- **What fails:** `ERROR_CAMERA_IN_USE` and `ERROR_MAX_CAMERAS_IN_USE` are `InUse`, and CameraX tries again by itself;
  `ERROR_CAMERA_DISABLED` is `Disabled`; `ERROR_OTHER_RECOVERABLE_ERROR` waits; the rest, and MediaPipe not starting,
  are `Broken`. This translation is a function with its tests on the JVM: the emulator cannot lose its camera.
- **The model** is downloaded by a Gradle task, from a fixed address and with its SHA-256, as
  [the trial](https://github.com/enylrad/argus/blob/63da656/trial/build.gradle.kts) did.
- **`com.google.android.play:ai-delivery` is left out**, and the
  [rules for R8](../research/live-checks.md#the-shrunk-app) travel with the module.
- **The manifest of `androidApp` removes** the permissions `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE` and
  `FOREGROUND_SERVICE_DATA_SYNC`, the services `TransportBackendDiscovery` and `JobInfoSchedulerService`, and the
  receiver `AlarmManagerSchedulerBroadcastReceiver`. The manifest of the tests of this module removes the same: they run
  in an app of their own. No build has the Internet until the panel needs it.
- **Its tests run on `Test_Phone`**, with `ANDROID_SERIAL=emulator-5554`: without it, Gradle installs them on every
  phone connected. They show MediaPipe pictures of the drawn face. Kover does not see them, so no coverage is asked of
  this module, and for that reason it holds no calculation.

### core/testing

- **The drawn face** is the one of [`drawn-face.js`](../design/drawn-face.js): the same pose, the same points and the
  same way of moving them. From a pose it gives a `FaceObservation`, through `faceOf`, and how the person is drawn. What
  is measured in it has to be what was asked for, so the distance of a pose is the one to the eyes: 3.47 cm less than in
  the sketch. Its gestures are written by hand: `eyeBlink` is what the openness lacks to 1, `jawOpen` and `mouthSmile`
  go up to 0.4, and the `eyeLook…` of the side it looks to, up to 0.5. `browOuterUp`, which nobody has measured in it,
  is what was asked for. `quality` lets this module hold raw colors.
- **It says the turn it has, and MediaPipe says less:** 44° of a head turned 50. So `core/vision` measures its eyes up to
  44°, one less than the loop below reaches. Between 44 and 50 what is checked is its landmarks, with the pose of a head
  that faces the lens.
- **`DrawnFaceSource`** plays it in a loop of 24 seconds, 30 images per second: it looks and blinks twice (4 s), closes
  its eyes (3 s), opens them (2 s), opens its mouth (2 s), smiles (2 s), turns 45° to each side (4 s), raises and lowers
  the chin (2 s), comes to 30 cm and goes to 60 (2 s), and leaves (3 s). It obeys the rhythm and has its `LiveImage`.
- It uses `delay`, so a test with virtual time does not wait. Previews use it too: R8 takes it out of the published
  build.

### core/designsystem

The values of the [sketch](../design/live.html), where each one has its name. Besides them:

- **Letters:** Atkinson Hyperlegible [Next](https://github.com/googlefonts/atkinson-hyperlegible-next) and
  [Mono](https://github.com/googlefonts/atkinson-hyperlegible-next-mono), the second for every number. Their files go in
  the module with their license (OFL 1.1).
- **Tones:** good and unknown. The dot of the answer is `--good` or `--quiet`, and the lines are those of `TONES` in
  [`drawn-face.js`](../design/drawn-face.js), the same in light and in dark because behind them there is a camera.
  Warning and bad come with phase 4, from there and from [`sketch.css`](../design/sketch.css).
- **The lines** have the widths and the dark edge of `drawLines`, in the same file. It also says from which size a face
  has a mesh, and that a closed eye has no iris.
- **Components:** text with its style, button, main button, toggle for the overlays, card, answer with its dot, large
  number and row of the list. Nothing of Material: they are few, and their look is our own.
- **The icon** of the sketch: the eye made of landmarks, with its version of a single color.

### feature/live

One `Insight` with everything of this page, and the `Home`. Its rules are in `model/`, one class for each thing
followed.

- **Closed eyes.** The mean of both is compared with the usual one: the median of the last 30 seconds in which they were
  open, or 0.85 until there are two seconds of them. They close below half of it and open above 60%.
- **Gaps.** Less than one second without a face, or with eyes that cannot be measured, does not cut a closure. After it,
  the closure ended in the last image in which they could be measured, and it is not a blink.
- **The second of case 3** is in what the card says, which keeps the last distance and turn. The measures are null in
  each image that does not have them, because they are what is recorded.
- **The overlays:** contour, mesh and arrow, on; numbers, off. The numbers are the openness beside each eye, outside the
  face. Which ones are on is kept while the app is open.
- **The image is one and the same** when the camera gets small: creating another would leave it black for a moment.

The screen asks for `Saving` when no overlay is on, and for `EveryImage` otherwise. It collects the session with its own
lifecycle, and that is all that turns the camera on and off.

### androidApp and panelApp

- **Each one gives its source and its `CameraAccess`.** The one of Android asks through its activity, and looks again
  each time the app is seen. On the panel, the drawn face and a permission that is always there.
- **The panel needs `kotlinx-coroutines-swing`.** Collecting with the lifecycle of a screen asks for `Dispatchers.Main`,
  and without it a computer has none: the panel fails when it opens.
- **Turning the phone does not create the activity again** (`configChanges`), so nothing starts over.
- **The thumbnail of the recent apps:** `setRecentsScreenshotEnabled(false)` since Android 13. On Android 12,
  `FLAG_SECURE`, which also forbids the screenshots.
- `debug` shows the drawn face on the emulator and the camera on a phone; `lab` and `release`, always the camera.

## Connections

- **Uses from other features:** nothing. It receives the ways in to them from `shared`.
- **Offers to other features:** nothing. Their cards, overlays and measures reach it through the session.
- **Without this feature:** the app opens with a button for each feature, and the camera is never turned on.

## Pull requests

In this order, but 3 can be done at any moment, and 7, 8 and 11 at any moment before the one that needs them. Until 14,
every build shows the drawn face.

| # | Delivers | Files | Level | Done when | State |
| --- | --- | --- | --- | --- | --- |
| 1 | The observation: landmarks, head and distance | `core/vision` | max | Each number is the one calculated by hand, also with the head turned, tilted and leaned at once. The lens of the Pixel 6a gives 0.83 held upright and 1.11 on its side | [x] |
| 2 | Eyes, gaze, gestures, light, sharpness and the lines | `core/vision` | max | Each number is the one calculated by hand, and an eye turned 50° is as open as facing the phone. The nose is there, and no line uses a point that does not exist | [x] |
| 3 | Faults put on purpose, with [PIT](https://github.com/hcoles/pitest) | `build-logic` | high | It fails when a module has less than 80% noticed, and names every fault that no test notices, such as those left by taking an assertion out | [x] |
| 4 | The drawn face: its observation and its drawing | `core/testing`, `quality` | extra | Each part of a pose measures what was asked for, alone and together. Open eyes stay above 0.6 and closed ones below 0.15, turned up to 50° and tilted up to 40°. Its previews look like the sketch | [x] |
| 5 | Detector, insight, measures, overlays and home | `core/feature`, `shared` | max | A made-up feature brings all of them without touching `shared`, and two homes are refused | [x] |
| 6 | The session and its rhythm | `core/session` | max | Cases 13, 14 and 15, with a made-up source that counts how many times it is turned on and off. 15 per second with 18, 20, 25 and 30 | [x] |
| 7 | The look: colors, letters, sizes, text, buttons and the icon | `core/designsystem`, `androidApp` | high | Like the sketch, in light and dark. The accepted debt about the placeholder goes away | [ ] |
| 8 | The pieces of the live screen: answer, large number, toggle, card and row | `core/designsystem` | high | Their previews are like the sketch. The toggle works with a keyboard and says whether it is on | [ ] |
| 9 | The live screen as the home, with the drawn face as its source | `core/testing`, `feature/live`, both apps | high | It moves on `Test_Phone` and on the panel, and turning the phone does not turn it off. Koin creates the session. "About" opens from below the image until 17 makes the list. Case 23 | [ ] |
| 10 | The lines | `feature/live` | high | The four overlays go over the drawn face, mirrored like it, also when it is small | [ ] |
| 11 | A closed list of what each build asks for | `quality`, `build-logic` | extra | It has the permissions, services, receivers and providers of `debug`, `lab` and `release`, and one more is refused | [ ] |
| 12 | MediaPipe, without a way out for its statistics | `core/camera`, `build-logic`, `androidApp` | extra | It finds the drawn face on `Test_Phone`. Case 4. Neither the builds nor the tests have where to send anything | [ ] |
| 13 | The camera as a source | `core/camera` | extra | Cases 11 and 16 on `Test_Phone`. Images arrive with `LiveImage` shown and without it | [ ] |
| 14 | The camera on the phone | `androidApp`, `feature/live` | extra | Cases 8 to 13, 17, 18 and 20, also in `lab`, which does not close. **The owner, on their phone:** the lines follow the face, and leaving turns the camera off | [ ] |
| 15 | What is read below: the card of each insight, and the one of this feature | `feature/live` | extra | Cases 1, 2, 3 and 5 to 7. **The owner:** closing the eyes is read at once, also with glasses, and a tape agrees at 30, 50 and 100 cm | [ ] |
| 16 | The measures of eyes and head | `feature/live` | extra | Each one with the drawn face and with gaps in the middle | [ ] |
| 17 | The list of data, with the toggles, tall and wide | `feature/live` | high | Cases 15 and 19 to 22 | [ ] |
| 18 | Gestures and image | `feature/live` | high | Each number moves with its gesture. The 51 are there, in both languages | [ ] |
| 19 | Review of the core | – | max | Every case and every rule has been looked at | [ ] |
| 20 | Review of the screen, and "Learned" | – | extra | The same, and the phase closes | [ ] |

On a real phone nothing is installed without asking.

## Decisions

- **The lines go over the live image** ([ADR 0009](../adr/0009-the-lines-are-drawn-over-the-live-image.md)), and **a
  detector answers image by image** ([ADR 0010](../adr/0010-a-detector-answers-image-by-image.md)).
- **The distance comes from the size of the head, not of the iris**, and trusts what the phone says of its lens. It
  supposes an average face: one 5% bigger is measured 5% nearer. Nobody has to calibrate anything.
- **The eyes are measured with landmarks and not with `eyeBlink`.** With the eyes closed, the gesture went from 0.51 to
  0.88 [in the trial](../research/vision-trial.md#eyes), depending on the light and the position. The height goes near
  0.
- **"Closed" is compared with the usual**, because the trial showed that no fixed limit works for every position. Phase
  4 will learn the one of the owner.
- **Permissions and services are a closed list** and not "everything but the Internet": a library that adds one with an
  update is noticed the same day.
- **The limits of light** of cases 7 and 8 are a first guess. Pull requests 14 and 15 try them on the phone, covering
  the camera and with the light off.
- **The answers are large** because the phone is not held in the hand: the trial and the checks were done at 40 cm to
  one meter. The distance and the turn go with them until the answers of phases 4 to 6 need the place.

## Open questions

None.

## Learned
