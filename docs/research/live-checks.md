# Checks before the live screen

What was tried on 2026-12-19, after [the trial](vision-trial.md), so that the spec of the live screen guesses nothing.
It corrects what the trial said about the distance. The code was thrown away.

## What it changes

| About | What is done now |
| --- | --- |
| [Distance](#distance) | The steadying of the image is turned off, and each phone says how its lens sees |
| [Eyes](#eyes) | Their width counts the depth, and their height does not |
| [Image behind the lines](#the-image-behind-the-lines) | The live one |
| [Statistics of MediaPipe](#the-statistics-of-mediapipe) | They have no way out, compared with an app that sends them |
| [Shrunk app](#the-shrunk-app) | It closes with MediaPipe inside unless a library is left out and three rules are added |
| [Drawn face](#the-drawn-face) | MediaPipe finds it: the camera can be tested without a real one |

## How it was checked

- **Devices:** the Pixel 6a of the trial, a Pixel 10 Pro with Android 17, and the emulator `Test_Phone`. The same
  libraries: CameraX 1.7.0 and MediaPipe 1.5.0, at 640×480 and on the CPU.
- **Drawn faces:** about a hundred, like the one of [the sketch](../design/README.md). Their turn, their distance and
  how open their eyes are is known exactly, so what MediaPipe says can be compared with the truth. Each one changes a
  single thing, and they were given as still pictures, without the smoothing that a video gets.
- **The owner**, in front of both phones, doing what a voice asked. Only numbers were written, and they were deleted
  afterwards, as the apps were. What was installed on the phones could not connect to the Internet.

## Distance

**Both phones steady the image by themselves, and nobody asks them to.** For that they cut its edges and do not say so:
the cut they declare is the whole sensor. The face looks bigger, and so nearer. The trial was measured like that.

| | Pixel 6a | Pixel 10 Pro |
| --- | --- | --- |
| How much the steadying cuts | 1.17 times | 1.16 times |
| The same pose, with it and without it | 51 and 60 cm | 53 and 61 cm |
| What the lens sees from top to bottom | 73° | 80° |
| What the distance of MediaPipe has to be multiplied by | 0.83 | 0.73 |
| From taking an image to having it, with it and without it | 98 and 99 ms | 81 and 81 ms |

The owner found it with a tape: the Pixel 6a said some 53 cm when there were 70 to their chin. Without the steadying,
and measuring to the eyes, what both phones said was almost the same as the tape. The cut explains 9 of those 17 cm; the
first time was from memory, so nothing can be said of the rest. Turning it off costs no time.

**Each phone declares its lens**: its focal length in pixels of the sensor, and CameraX says how many of them make one
of the image. The sensor of the Pixel 10 Pro is wider than the image, which loses its ends, and that is counted too.

With drawn faces, whose distance to the middle of the head is known. The eyes are 3.5 cm nearer:

| Real, in cm | 25 | 30 | 40 | 50 | 60 | 80 | 100 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Measured | 24.8 | 29.9 | 40.7 | 51.1 | 61.8 | 81.7 | 98.6 |

It goes up to 9% too far with the chin up or the head on a shoulder, and to 14% with the head turned 60°. The size of
the iris, the other way of knowing the distance, fell short by 11 to 19%: at one meter it is 5 pixels wide.

## Eyes

How open an eye is, as its height divided by its width. The trial measured both flat, on the image. Then the eye that is
further seems to open as the head turns: up to 1.00 in a drawn face and 2.30 in the owner's, past 60°. Counting the
depth in both, closed lids never meet. These are drawn faces, turned up to 50° or tilted up to 40°, the mean of both
eyes:

| | Open | Closed | Closed for each open one, at worst |
| --- | --- | --- | --- |
| Both flat | 0.27 to 0.63 | 0.01 to 0.17 | 0.37 |
| Both in depth | 0.28 to 0.35 | 0.05 to 0.19 | 0.57 |
| **The width in depth and the height flat** | 0.26 to 0.35 | 0.01 to 0.09 | 0.32 |

Facing the phone, the owner's measured flat gave 0.35 open and 0.05 closed. Two limits that stay:

- **Looking down is measured as closing them:** 0.04 with the eyes only. With the chin 40° down but looking at the phone
  they were as open as ever, 0.33. The trial gave 0.11 there, and its voice did not say where to look.
- **Turning the head too much loses the face.** It was lost at 58° and found again at 62°, on the way back.

## The image behind the lines

The owner tried both ways on the Pixel 6a, moving fast, and **chose the live image**: the analyzed one goes in fits and
starts. An analyzed image can only be drawn when its analysis ends, between 123 and 148 ms after it was taken. On a
screen of 60 Hz that leaves 3 of each 10 for longer or for less than the rest. As the camera takes them, 6 of each 100.

## The statistics of MediaPipe

Two apps, the same except for the service `TransportBackendDiscovery`, with Internet and on the emulator:

| | With it | Without it |
| --- | --- | --- |
| On creating MediaPipe, and every 30 seconds | It keeps what happened and plans to send it | `Transport backend 'cct' is not registered` |
| After 33 seconds | Google answers, and 2,171 bytes have gone out | Nothing has gone out |
| After 80 seconds | Not looked at | Nothing has gone out and nothing is planned |

They say the name and the version of the app, the one of MediaPipe, how many images it analyzes and how long it takes.
The library adds the model of the phone, its version of Android, language, country, network operator and time zone.
There is no image and no landmark in them. MediaPipe has no switch: it always creates the part that sends.

## The shrunk app

`lab` and the published build go through R8. With MediaPipe inside they close, for three reasons:

| When | Why | Way out |
| --- | --- | --- |
| On opening the app | LiteRT brings the delivery of models of Google Play, and with it WorkManager, whose database R8 breaks. The permission to start with the phone comes from there too | Leaving `com.google.android.play:ai-delivery` out: the model goes inside the app |
| On creating MediaPipe | protobuf looks for its fields by their name | The first rule |
| On creating MediaPipe | Its log looks for who called it | The second rule |

```
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { <fields>; }
-keep class com.google.common.flogger.** { *; }
-keep class com.google.mediapipe.framework.** { *; }
-dontwarn com.google.mediapipe.proto.CalculatorProfileProto$CalculatorProfile
-dontwarn com.google.mediapipe.proto.GraphTemplateProto$CalculatorGraphTemplate
```

The third keeps what the native code calls by name, and the last two are classes that the package names and does not
bring. With them it worked on the emulator and on the Pixel 6a, also with the permission of the camera as the only one.

**The model has to be handed over in memory.** When MediaPipe reads it from the app, the emulator closes the app in 5 of
6 runs of 30 times, with and without R8, in the builds that are not for debugging. In memory it worked 120 times of 120.
On the Pixel 6a both ways worked, 150 of 150. It takes 3.8 MB.

## The drawn face

MediaPipe found it in 96 of 98 poses. The other two were at 120 cm. What it says of the head, in degrees:

| Real | −60 | −40 | −30 | −20 | 0 | 20 | 30 | 40 | 60 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Turn, to the left of the person | −52 | −34 | −26 | −18 | 1 | 21 | 30 | 38 | 52 |
| Tilt, with the chin up | | −41 | −30 | −21 | −5 | 13 | 28 | 41 | |

The lean was right to within half a degree, up to 45°, with the head facing the phone.

Of the gestures, from 0 to 1: looking fully aside gave 0.5 to 0.6, and up or down 0.3. With the mouth wide open
`jawOpen` gave 0.42, and 0.64 in the owner's; smiling, `mouthSmile` gave 0.41 and 0.75.

## What could not be measured

- **How far the tape and the phone were.** The owner said "almost the same", without a figure.
- **The viewfinder of CameraX for Compose.** The live image was drawn on a `TextureView`, which is what it uses inside
  in the mode the spec asks for.
- **The eyes of a real face in the way that was chosen.** It was calculated with the drawn ones. From the owner's only
  the other two ways were written, and this one is never above either.
- **Other phones.** One that steadies the image in another way, or that declares its lens wrong, will say another
  distance.
- **The stutter on the screen itself.** It is calculated from when each image was ready.
