# 0006. The image is never kept and leaves only by cable

Date: 2026-12-18 · Status: accepted

## Context

The camera looks at a real person, and the panel needs that image. MediaPipe
[says](https://developers.google.com/edge/mediapipe/legal/tos) that it does not send images, but that it does send
statistics to Google: the app, the device, and how much and how fast it is used. It gives no way to turn them off.

## Decision

- The image lives in memory. It is neither stored nor logged, and recordings hold numbers.
- It leaves the phone only through `feature/panel-link`, by the USB cable (`adb reverse`), towards a panel that listens
  only inside the computer. That module is only in the test builds, `debug` and `lab`.
- The published build has no Internet permission.
- Of its owner's face, Argus keeps only the faceprint: encrypted, out of the backups, with a button to forget it.

## Discarded alternatives

- **The panel over Wi-Fi.** Anybody on the network could try to see the camera. It needs a pairing code, encryption and
  the [local network permission](https://developer.android.com/privacy-and-security/local-network-permission) of Android 17.
- **A switch in the published app.** It would be a promise. Without the permission there is nothing to promise.
- **Recording the video.** The models could run on it again, but a face would stay on a disk.

## Consequences

- Neither Argus nor the libraries inside it can send anything over the network from the published build. A library can
  add the permission by itself when the app is built, so it is taken out on purpose and a check reads the result.
- The test builds do have the permission, because the cable needs it, so **the statistics of MediaPipe can leave from
  them**. Only the owner uses them, and the spec of `core/camera` looks for a way to prevent it. Whoever publishes a
  build with Internet has to ask for consent: the terms of MediaPipe say so.
- The panel needs the cable and `adb`. An iPhone does not work with `adb`, so it will need the Wi-Fi.
- With the cable the phone is charging, so the test builds also record on the phone to measure its consumption.
