# 0002. Numbers with their own time go through the app, not images

Date: 2026-12-18 · Status: accepted

## Context

Several detectors watch the same face, on the phone and on the panel, live and from a recording. Most of what they say
depends on time: a microsleep is nothing but the eyes closed for long enough.

## Decision

Each image is analyzed once and becomes an observation: numbers, with the time the image was taken. Detectors receive
only observations, and the only clock they know is that time. Identity and age, which do need pixels, get a crop of the
face that lives in the memory of the phone.

## Discarded alternatives

- **Each detector looks at the image.** It would be analyzed several times, a test would need photos of people, and the
  panel could not repeat a recording without video.
- **The time of the analysis.** On a slow phone the images arrive late and eyes would seem closed for longer. Tests
  would have to wait, and a recording would give another result at another speed.

## Consequences

- Tests do not wait, and a recording gives the same result at any speed.
- A recording is small and shows nobody's face.
- Something that the observation lacks is a change in `core/vision`, not in the detector.
- The models of identity and age cannot run again on a recording: it keeps the numbers they gave, not the crop.
