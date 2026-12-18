# 0005. MediaPipe for the face, LiteRT for identity and age

Date: 2026-12-18 · Status: accepted

## Context

The lines, drowsiness and the gestures need the same things: many points to draw, how open each eye and the mouth are,
and where the head points. The thresholds should still be valid on an iPhone one day.

## Decision

- **Face and eyes:** [MediaPipe Face Landmarker](https://developers.google.com/edge/mediapipe/solutions/vision/face_landmarker).
  One file gives 478 landmarks, 52 gestures (`jawOpen` among them) and the position of the head, on Android and on iOS.
- **Images:** CameraX. Only `core/camera` knows it and MediaPipe.
- **Identity and age:** LiteRT, which MediaPipe already brings. The same code
  [chooses CPU, GPU or NPU](https://developers.google.com/edge/litert/next/npu).
- **The files of the models** are not in git. A Gradle task downloads each one from a fixed address and checks its
  SHA-256. Their license has to allow anybody to use them.

## Discarded alternatives

- **ML Kit, faces.** It says whether [the eyes are open and there is a smile](https://developers.google.com/ml-kit/vision/face-detection),
  but not how open the mouth is, so there would be no yawns.
- **ML Kit, mesh.** 468 points and no gestures, [in beta](https://developers.google.com/ml-kit/vision/face-mesh-detection),
  with a guide only for Android.
- **ONNX Runtime from the start.** Another engine inside the app. It is the second option for identity, if converting
  the model to LiteRT loses precision.

## Consequences

- Android 12 (API 31) is the minimum: the NPU asks for it.
- MediaPipe sends statistics of use to Google. [ADR 0006](0006-the-image-leaves-only-by-cable.md) deals with it.
- The first build of each computer, and CI, need a connection to download the models.
- Replacing MediaPipe is a change in one module, but its thresholds would have to be adjusted again.
