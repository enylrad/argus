# 0004. The session owns the camera, not the screen

Date: 2026-12-18 · Status: accepted

## Context

For now the camera works only while the app is on the screen. Watching in the background is wanted later, and it has to
be easy to add. The usual way in Android ties the camera to the screen that shows it.

## Decision

`WatchSession` turns the camera on and off, measures it and hands out what it sees. There is only one. A screen does not
open the camera: it keeps the session alive while it is visible.

## Discarded alternatives

- **The camera tied to the screen.** It is simpler, but going to the background would mean moving the detection, and
  each screen that needs a face would open its own camera.
- **The background from the beginning.** Android asks for
  [a service of type `camera`, its permissions, and starting it with the app visible](https://developer.android.com/develop/background-work/services/fgs/service-types).
  It also spends more battery, and nobody needs it yet.

## Consequences

- The background will be a module with a service that keeps the session alive. Neither the detection nor the screens
  change.
- Turning the camera off when nobody is watching is now our work, not Android's. It has its own tests: a camera left on
  is a failure of privacy, not only of battery.
