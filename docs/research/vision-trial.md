# Trial of the vision

What the phone of the owner can do, measured on 2026-12-19 before building the core. It closes
[phase 1](../ROADMAP.md#phase-1-trial). The code was thrown away: it is the
[commit the measures were taken with](https://github.com/enylrad/argus/tree/63da656/trial), in a branch that is never
merged.

## What is chosen

| What | Choice | Why |
| --- | --- | --- |
| Resolution | 640×480 | It loses no image, its lines are the closest to the face, and the eyes are told apart at one meter. 1280×960 loses 18% of the images and sees the eyes no better |
| Processor | CPU, with the GPU as an option | It is the only one whose slowest 5% fits in the 34 ms between two images. The GPU spends 10% less, is slower, and does not work on the emulator |
| Rhythm, with the lines on the screen | Every image the camera gives, 25 to 30 per second | At half of them the lines go from 40 to 80 ms behind the image |
| Rhythm, when nobody looks at the lines | 15 per second | It misses no closure of half a second or more, and the analysis spends about 40% less |

The rule was set before measuring: the cheapest that fits its slowest 5% between two images, keeps its speed for
15 minutes, and tells open from closed eyes in ordinary situations.

## How it was measured

- **Phone:** Pixel 6a with a beta of Android 17, build `DP11.261109.008.A1`. It updated itself to `DP11.261109.014`
  before the last measure, the video through the cable.
- **Libraries:** CameraX 1.7.0 and MediaPipe Face Landmarker 1.5.0, following one face, with its 52 gestures and the
  position of the head. Compiled as a published app, with nothing attached to it.
- **Times:** each image carries the time it was taken. The time of the image on the screen and of the lines over it was
  read each time the screen was drawn. 99.8% of the images on the screen had the exact time of one the camera took, so
  both clocks are the same.
- **Privacy:** only numbers were written. No image and no landmark was stored, and the numbers were deleted afterwards.

"Slowest 5%" is the time that 95 of each 100 images do not reach.

## Speed

25 seconds of each, after 5 of warming up, with 37 lux: a room with a lamp.

| Resolution and processor | Images per second | Lost | Median | Slowest 5% | Lines behind the image | Lines behind the world |
| --- | --- | --- | --- | --- | --- | --- |
| 640×480, CPU | 29.5 | 0% | 20 ms | 32 ms | 34 ms, one image | 136 ms |
| 640×480, GPU | 29.4 | 0.1% | 29 ms | 35 ms | 34 ms, one image | 150 ms |
| 1280×960, CPU | 24.1 | 18% | 30 ms | 45 ms | 68 ms, two images | 177 ms |
| 1280×960, GPU | 18.6 | 37% | 38 ms | 51 ms | 68 ms, two images | 198 ms |

The last row is from 15 seconds. The median is of the detection, and the slowest 5% also counts copying the image. The
lines at 640×480 looked right to the owner, and late at more resolution.

**With little light the camera is what limits.** In a first run, with 6 to 17 lux, it gave 25 to 30 images per second at
640×480 and 20 at more resolution, because it needs up to 50 ms of exposure. There 1440×1080 lost 15 to 21% of the
images and its lines were 101 ms behind. The two passes of that run differ by more than 10% at 640×480, 29.5 and 24.9
images per second, because the light was falling, not because the phone was warm.

Other things it showed:

- **Most of the delay is the camera.** An image takes 98 ms to reach the analysis, and the detection adds 20.
- **The gestures are almost free:** without them the detection takes 1 ms less, which is within the noise.
- **Drawing the analyzed image with its own lines** makes them match always. With little light, the image is then 149 ms
  behind the world, in the place of 122. It is the way out if the lines are ever seen late.
- **The distance of MediaPipe has to be corrected on each phone.** It supposes a lens that sees 63° from top to bottom,
  and this one sees 73°: it has to be multiplied by 0.83. It was not compared with a ruler.

## Temperature and battery

At 640×480, without the cable, with the screen at half of its brightness and little light, 2 to 20 lux. The
consumption is of the whole phone.

| What | Time | Images per second | Consumption | Battery |
| --- | --- | --- | --- | --- |
| GPU | 15 min | 24.9 | 2.42 W | From 28.8 to 29.5 °C at most |
| CPU | 15 min | 25.0 | 2.69 W | From 28.8 to 30.2 °C |
| Only the camera and the screen | 7 min | 19.8 | 1.86 W | From 29.1 down to 27.1 °C |
| CPU, asked for 15 per second | 7 min | 12.7 | 2.35 W | From 27.1 to 27.9 °C |

Neither slowed down in 15 minutes, and Android gave no warning of heat. The charge counter of the battery gives the same
consumption within 1%. The analysis is what each row spends over the camera alone: 0.83 W on the CPU, 0.56 on the GPU,
and 0.49 on the CPU with half of the images. Alone, the camera chose to give fewer images, so its row may be a little
low.

**Asking for 15 gave 12.7**, because the camera was giving 25 and one of each two was skipped. The session has to choose
among what the camera gives, not to count on 30.

## Eyes

On the CPU, at 640×480 and with 30 to 40 lux unless it says otherwise. A voice said when to open and close them, and the
first 2.5 seconds after each order are left out. The gesture is the mean of `eyeBlinkLeft` and `eyeBlinkRight`. The
height is the one of the eye divided by its width, from the landmarks. Both are medians, open and then closed.

| Situation | Gesture | Height | Told apart |
| --- | --- | --- | --- |
| Facing the phone | 0.12 → 0.79 | 0.31 → 0.02 | Yes |
| Clear glasses | 0.10 → 0.78 | 0.33 → 0.01 | Yes |
| At one meter | 0.20 → 0.88 | 0.30 → 0.03 | Yes |
| At one meter, 1280×960 | 0.27 → 0.85 | 0.28 → 0.02 | Yes, the same |
| Almost dark, 6 lux | 0.10 → 0.56 | 0.35 → 0.13 | Yes, with less margin |
| Almost dark, clear glasses | 0.12 → 0.51 | 0.34 → 0.14 | Yes, with less margin |
| Head turned 49° to the left | 0.28 → 0.78 | 0.45 → 0.07 | Yes |
| Chin up, 42° | 0.16 → 0.70 | 0.20 → 0.10 | Yes |
| Chin down, 34° | 0.45 → 0.57 | 0.11 → 0.08 | Hardly: open eyes look half closed |
| Head turned 59° to the right | 0.16 → 0.29 | No meaning | No: the face is lost in half of the images |
| Sunglasses | 0.05 → 0.06 | 0.32 → 0.32 | **No: always open** |

What it means for what comes next:

- **Closed eyes behind sunglasses look open, and nothing says so.** Drowsiness has to answer "I can't see your eyes"
  there, and that needs another signal, because the face is found and the numbers look healthy.
- **No fixed limit works for every position.** It depends on the light and on where the head points.
  Learning how open the eyes of the owner normally are, as phase 4 plans, is needed and not a refinement.
- **Looking down looks like falling asleep.** The position of the head has to take part.

### How many images are needed

Half an hour of natural blinks, recorded at 25 per second, with images taken away:

| Images per second | Blinks missed | Closures of 500 ms or more missed |
| --- | --- | --- |
| 15 | 10% | None of 8 |
| 10 | 23% | None of 8 |
| 5 | 47% | None of 8 |

15 per second is enough for a microsleep, which lasts a second or more. Counting blinks needs every image: half of them
last 80 ms or less.

## With the screen off

Two and a half minutes of each with a service, and 40 seconds without it. 640×480, on battery.

| What keeps it on | Images |
| --- | --- |
| Nothing | Android stops them after 6 seconds |
| A `camera` service | They go on until the end: 14.6 per second analyzed |
| The same, keeping the processor awake | They go on until the end: 14.5 per second |

**The analysis becomes three times slower**, 59 ms for each image in the place of 19, on the CPU and also on the GPU (62
ms, in 50 seconds). That is the most it gives, just under 15 per second. The phone spends 1.7 to 1.8 W, and keeping the
processor awake adds nothing. Longer times, when Android saves more, were not tried.

## The connection through the cable

**It needs no permission of the local network.** `adb reverse` on Android 17, in an app made for Android 17 (API 37):

| Permission | The computer, through `adb reverse` | Another device of the network |
| --- | --- | --- |
| Not declared | Connects | Refused: the time runs out |
| Declared and denied | Connects | Refused: the time runs out |
| Granted | Connects | Connects |

The last column shows that the restriction was working. The Internet permission is needed even for the cable.

**Sending the video slows nothing at 640×480.** Each image is compressed as JPEG with quality 70 on a thread of its own.
The program of the computer answered each one and threw it away. Two passes of 25 seconds, with 5 lux:

| Resolution, CPU | Sent per second | Size of each | Compressing it | Sending it, with its answer | From the world to the computer |
| --- | --- | --- | --- | --- | --- |
| 640×480 | 24.9, all of them | 13 KB, 2.5 Mbit/s | 5 ms | 3 ms | 151 ms |
| 1280×960 | 13.6 and 18.9 | 60 KB, 7 to 9 Mbit/s | 19 to 24 ms | 4 ms | 192 to 251 ms |

At 640×480 the detection takes 22 ms with the video and 23 without it. At 1280×960 the two passes differ by more between
them, 49 and 33 ms with and without video, than because of the video. The phone had just updated itself, and that may be
why. The consumption of the video is unknown: the cable charges the phone.

## The statistics of MediaPipe

They go out through a library of Google, `datatransport`. Removing its service `TransportBackendDiscovery` from the
manifest leaves them without a way out: it says that its destination is not registered and drops them. It was seen in
the messages of the emulator, and not compared with an app that keeps the service. MediaPipe also adds permissions
nobody asked for, such as starting with the phone, and the manifest can remove them.

## What could not be measured

- **One phone, one face and one afternoon.** Another phone, above all a slower one, can give other numbers.
- **A beta of Android 17.** The final version can behave in another way.
- **The panel itself.** The computer only answered: receiving the video and drawing it will add its own delay.
- **Daylight, and 1440×1080 with good light.** All was measured with 37 lux or less.
- **The eyes in complete darkness**, 0 lux. In a run where the voice was not heard they never looked closed. It was not
  repeated, so it is a doubt and not a result.
- **The eyes with the GPU.** Every situation was measured with the CPU.
- **The consumption of the GPU at 15 images per second.** If the battery ever matters more than the delay, it is the
  next thing to measure.
- **The last milliseconds of the screen.** The delay is measured until the image is handed to it.
- **The NPU.** MediaPipe 1.5.0 offers it and it was not tried.
