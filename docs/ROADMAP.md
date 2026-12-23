# Roadmap

What is done and what comes next. A pull request marks its own work and adds its link.

**State:** `[ ]` not started · `[x]` built; its links say whether it is merged. **Level** is the effort the work is done
with, explained in [the workflow](WORKFLOW.md#effort). Work without one takes it from the table there.

## Phases

| Phase | Delivers | Closes when |
| --- | --- | --- |
| 0. Foundations | Rules, skeleton, checks and the way a feature is plugged in | A fault put on purpose is refused, and removing a feature is deleting its module and one line |
| 1. Trial | Numbers measured on the owner's phone | Resolution, rhythm and processor are chosen with numbers |
| 2. Core and live screen | The camera with the lines over it | The lines follow the face and leaving the app turns the camera off |
| 3. Panel | The same on a computer, with charts and recordings | Both show the same, and **the core closes** |
| 4. Am I falling asleep? | Drowsiness and its alert | Its spec says so |
| 5. Is it me? | Recognizing its owner | Its spec says so |
| 6. How old do I look? | An apparent age | Its spec says so |
| 7. Version 0.1.0 | Something anybody can install | The signed APK is in the releases of GitHub |

Phases 1 to 6 end with the owner trying it on their phone.

## Phase 0. Foundations

| State | Work | Level | Done when |
| --- | --- | --- | --- |
| `[x]` | Rules and way of working · [#1](https://github.com/enylrad/argus/pull/1) | medium | Any session can work from what the repository says |
| `[x]` | What Argus is: these documents, the first decisions and the sketches · [#7](https://github.com/enylrad/argus/pull/7) [#8](https://github.com/enylrad/argus/pull/8) [#9](https://github.com/enylrad/argus/pull/9) | extra | Every decision taken so far is written |
| `[x]` | Skeleton: Gradle, `build-logic`, `shared`, `androidApp`, `panelApp` · [#2](https://github.com/enylrad/argus/pull/2) [#3](https://github.com/enylrad/argus/pull/3) | high | The app opens on `Test_Phone`, the panel on Windows, and the shared code compiles for iOS |
| `[x]` | ktlint, detekt, lint, coverage, hooks, guards and CI · [#4](https://github.com/enylrad/argus/pull/4) [#5](https://github.com/enylrad/argus/pull/5) [#6](https://github.com/enylrad/argus/pull/6) | high | A wrong message or a broken test does not get through |
| `[x]` | `quality/`: tests of the architecture, the documents and hidden debt · [#10](https://github.com/enylrad/argus/pull/10) [#11](https://github.com/enylrad/argus/pull/11) [#12](https://github.com/enylrad/argus/pull/12) | extra | Each rule fires when it is broken |
| `[x]` | `core/feature` and Metro graph (entry points ready for `debug`/`lab`/`release` and `panelApp`) · [#17](https://github.com/enylrad/argus/pull/17) [#18](https://github.com/enylrad/argus/pull/18) | max | A module can contribute a `Feature` without touching `shared` internals |
| `[x]` | The graph, with Koin instead of Metro · [#22](https://github.com/enylrad/argus/pull/22) | max | A missing piece does not compile, and a feature that would be left out is refused |
| `[x]` | Navigation 3 and `feature/settings` with "About" · [#16](https://github.com/enylrad/argus/pull/16) [#17](https://github.com/enylrad/argus/pull/17) [#19](https://github.com/enylrad/argus/pull/19) | high | Removing the feature is deleting its module and one line |

## Phase 1. Trial

| State | Work | Level | Done when |
| --- | --- | --- | --- |
| `[x]` | [The report of the trial](research/vision-trial.md) · [#24](https://github.com/enylrad/argus/pull/24) | high | Resolution, rhythm and processor are chosen with numbers, and it says what could not be measured |

It chose 640×480, the CPU and every image the camera gives, or 15 per second when nobody looks at the lines. The code
was thrown away: it stays in the branch `trial/vision`, which is never merged. The report answers:

- Images per second, and milliseconds for each one, with the CPU and with the GPU.
- Temperature and battery after a while.
- The eyes with glasses, with little light and with the head turned.
- How late the lines are with respect to the image.
- The connection through the cable: what sending the video costs, and whether Android 17 asks for its
  [local network permission](https://developer.android.com/privacy-and-security/local-network-permission). Google does
  not say what happens with connections inside the phone.
- Whether the camera goes on with the screen off, for the future.

## Phase 2. Core and live screen

The numbers are those of [the spec](features/live.md#pull-requests), which says what each one delivers and when it is
done.

| State | Work | Level |
| --- | --- | --- |
| `[x]` | [Spec](features/live.md), with [its look](design/README.md) and [what was checked for it](research/live-checks.md) · [#25](https://github.com/enylrad/argus/pull/25) [#26](https://github.com/enylrad/argus/pull/26) [#27](https://github.com/enylrad/argus/pull/27) | max |
| `[x]` | 1 and 2. `core/vision`: what is measured in an image · [#28](https://github.com/enylrad/argus/pull/28) [#29](https://github.com/enylrad/argus/pull/29) [#30](https://github.com/enylrad/argus/pull/30) | max |
| `[x]` | 3. [Faults put on purpose](WORKFLOW.md#faults-put-on-purpose) · [#31](https://github.com/enylrad/argus/pull/31) | high |
| `[x]` | 4. `core/testing`: the drawn face · [#32](https://github.com/enylrad/argus/pull/32) [#33](https://github.com/enylrad/argus/pull/33) | extra |
| `[x]` | 5 and 6. `core/feature` and `core/session`: what a feature follows, and the session · [#34](https://github.com/enylrad/argus/pull/34) [#35](https://github.com/enylrad/argus/pull/35) [#37](https://github.com/enylrad/argus/pull/37) [#38](https://github.com/enylrad/argus/pull/38) [#39](https://github.com/enylrad/argus/pull/39) | max |
| `[ ]` | 7 and 8. `core/designsystem`: the real look, in the place of the placeholder | high |
| `[ ]` | 9 and 10. `feature/live`: the live image with its lines | high |
| `[ ]` | 11. A closed list of the permissions and services of each build | extra |
| `[ ]` | 12 to 14. `core/camera`, and the camera on the phone | extra |
| `[ ]` | 15 and 16. `feature/live`: what is read below, and the measures of eyes and head | extra |
| `[ ]` | 17 and 18. `feature/live`: the list of data, and the measures of gestures and image | high |
| `[ ]` | 19. Review: the core | max |
| `[ ]` | 20. Review: the screen | extra |
| `[ ]` | Claude commands (`/feature-spec`, `/feature-pr`, `/review-pr`, `/core-pr`) and hooks, and `docs/REUSE.md`, once the workflow has been proved on a real feature | medium |

**Closes when** the lines follow the face without a delay that can be noticed, closing the eyes shows at once, leaving
the app turns the camera off and coming back turns it on, and the emulator works with the drawn face.

## Phase 3. Panel

| State | Work, in order | Level |
| --- | --- | --- |
| `[ ]` | `core/telemetry` and `feature/panel-link`: the messages, the connection, and the image with its lines | extra |
| `[ ]` | `feature/device`: temperature, battery, memory and sensors of the phone | high |
| `[ ]` | The list of measures and the large chart | high |
| `[ ]` | Recording, on the computer and on the phone, and repeating | extra |
| `[ ]` | Views, comparing and exporting | high |
| `[ ]` | Choosing from the computer the camera, the resolution and the processor | high |
| `[ ]` | Review that closes the core | max |

**Closes when** Windows shows at once the same image and the same data as the phone, unplugging and plugging recovers,
repeating a recording gives the same result, and declaring a new measure is enough to see it, record it and export it.

- Clicking a measure draws it large. Several go in the same chart, with the events marked on it.
- Each one has its minimum, mean, maximum and worst 5%.
- There are views for Sleep, Face and Performance, and the ones the owner makes.
- Two recordings can be compared: CPU and GPU, with and without glasses.
- A recording is exported as CSV, to open it in a spreadsheet.
- The video can be turned off, to measure performance without what it costs.
- The phone records too, because its consumption can only be measured without the cable. The panel opens it later.

## Phase 4. Am I falling asleep?

**Level:** spec, max. Logic, extra. Card, alert and settings, high. Review, extra.

It learns how open the eyes of its owner normally are, and says awake, tired, microsleep, asleep, or "I can't see your
eyes". It uses how long they are closed, the yawns and the nods. A simple alert vibrates and sounds.

Phases 1 and 2 leave it two problems: [behind sunglasses](research/vision-trial.md#eyes) closed eyes are measured as
open, and [looking down](research/live-checks.md#eyes), with the chin down or not, is measured as closing them.

It starts with a microsleep between 1 and 2 seconds and asleep from 3. Those values are attributed to
[Euro NCAP](https://cdn.euroncap.com/cars/assets/SD_202_Driver_Monitoring_Test_Procedure_v1_2_d3420cb629.pdf) and
**nobody has confirmed them in its document yet**: the spec does. They are then adjusted on the panel, repeating
recordings.

## Phase 5. Is it me?

**Level:** spec and keeping the faceprint, max. Model, extra. Screens, high. Review, max.

The owner registers their face. The reading is "you", "somebody else" or "I don't know", decided with several images.
`core/inference` and `core/storage` are born here, when something needs them.

The model is [SFace](https://huggingface.co/opencv/face_recognition_sface) (Apache 2.0, 10 MB in its reduced version),
converted to LiteRT and compared with the original. If it loses precision, ONNX Runtime reads it as it is.

## Phase 6. How old do I look?

**Level:** spec, extra. Model and card, high. Review, extra.

An approximation that settles over time, never an exact figure. Two models are compared, both Apache 2.0:
[tinylens](https://huggingface.co/tinylens/age-classifier-small), with nine ranges, published in December 2026 by a
little known account; and [Intel's](https://github.com/openvinotoolkit/open_model_zoo/blob/master/models/intel/age-gender-recognition-retail-0013/README.md),
which gives years.

## Phase 7. Version 0.1.0

**Level:** licenses and README, medium. Privacy and security review before publishing, max.

A screen with the licenses, a README with screenshots of the drawn face, and a signed APK in the releases of GitHub.

## Later, in any order

| What | Where it fits | Level | What is known |
| --- | --- | --- | --- |
| Background | A service that keeps the session alive | extra | It has to be turned on from the app, and [cannot start with the phone](https://developer.android.com/develop/background-work/services/fgs/service-types). It carries a fixed notification |
| NPU | `core/inference` | high | LiteRT supports the [chips of Google](https://developers.google.com/edge/litert/next/npu) in beta, and only with models compiled beforehand |
| Pulse through the camera | Another detector | extra | One reading every few seconds, with good light. A watch would allow checking it |
| External camera | Another source in `core/camera` | high | A Wi-Fi camera board (ESP32-CAM) is the direct way: in 2025 [CameraX did not support USB webcams](https://groups.google.com/a/android.com/g/camerax-developers/c/0Q5DHEE-FZo) |
| Devices that react | Another output | high | A light or a buzzer, over Bluetooth or Wi-Fi |
| Watch | Another source: pulse and movement | extra | It needs an app on the watch |
| Panel over Wi-Fi | `feature/panel-link` | max | The image would cross the network: it needs the local network permission, a pairing code and encryption. An iPhone needs it |
| iOS | The iOS side of each piece, and a small app | extra | GitHub [lends Macs](https://docs.github.com/en/actions/reference/runners/github-hosted-runners) to public repositories. Installing it on an iPhone needs an Apple account |

## Measures

| Group | Measures | Phase |
| --- | --- | --- |
| Eyes | Openness of each one, blinks per minute and how long they last, time closed, longest closure, where they look | 2 |
| Head | Turn, tilt, lean, movement, and distance to the phone | 2 |
| Gestures | Mouth, smile, eyebrows, narrowed eyes and the rest of the 51; whether the person is talking | 2 |
| Image | Light, sharpness, exposure, ISO and resolution, to know whether the detection fails or the light does | 2 |
| Performance | Images per second and lost, milliseconds of each step, delay to the screen and to the computer, processor, memory | 3 |
| Phone | Temperature, margin before it slows down, battery, consumption, ambient light and movement of the device | 3 |
| Drowsiness | Level from 0 to 100, microsleeps, yawns, nods, and time since the last one | 4 |
| Identity | Likeness to the owner, faces in sight, and how long they have been there | 5 |
| Age | Range, share of each of the nine ranges, and how much it varies | 6 |
| Pulse | Beats per minute, and quality of the signal | Later |

## Accepted debt

What is put off on purpose. An entry leaves when it is paid.

| What | Why | Since | Until |
| --- | --- | --- | --- |
| detekt is an alpha version | The last stable one neither runs on JDK 25 nor reads Kotlin 2 | 2026-12-18 | detekt 2.0 |
| detekt runs in a process of its own, which is slower | Inside the one of Gradle it [keeps the jars of the modules open](https://github.com/detekt/detekt/issues/9793) | 2026-12-18 | The version of detekt that closes them |
| The compiler plugin of Koin is a beta version | The last stable one does not compile with Kotlin 2.5.0 | 2026-12-19 | Version 1.3.0 of the plugin |
| The look of the app is a placeholder: black and white, in `core/designsystem` | The real colors, type and spacing have not been chosen yet | 2026-12-18 | Phase 2 |
| The shared code compiles for iOS, but its tests do not run there | It needs a Mac | 2026-12-18 | iOS |
