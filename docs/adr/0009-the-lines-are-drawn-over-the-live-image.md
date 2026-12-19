# 0009. The lines are drawn over the live image

Date: 2026-12-19 · Status: accepted

## Context

Analyzing an image takes a while, so its lines are ready when the screen already shows the next one: at 640×480, 34 ms
later ([trial](../research/vision-trial.md#speed)). The other way is to show the analyzed image, whose lines always
match. The owner tried both on their phone, and
[the analyzed one stutters](../research/live-checks.md#the-image-behind-the-lines): each image appears when its analysis
ends, and not all of them take the same.

## Decision

- **On the phone, the lines of the last observation are drawn over the live image.** The image goes from the camera to
  the screen without passing through the session: only numbers go through it.
- **On the panel, each image arrives with its time and its lines are drawn over it.** There, both come by cable.
- The code that draws the lines is the same. What is behind them belongs to the source.

## Discarded alternatives

- **Showing the analyzed image.** One camera stream and the same path as the panel, but it stutters, it is softer and it
  is seen some 30 ms later.
- **Holding back the live image until its lines are ready**, with an
  [effect of CameraX](https://developer.android.com/reference/androidx/camera/effects/OverlayEffect). They would match,
  and the same wait would make everything late: 136 ms after the world in the place of 102.
- **Guessing where the face will be.** It hides the delay with data that nobody measured.

## Consequences

- In a fast movement the lines go one image behind. At more resolution it would be two, and it shows: 640×480 stays.
- The camera gives two streams, and both have to see the same: the same shape and no cut of their own.
- The session never holds an image, so there is none to forget when the camera goes off.
- A source that has no image, such as a recording, shows only the lines.
