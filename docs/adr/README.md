# Decisions

One file per decision that is expensive to undo and that someone could reasonably have taken differently. Numbers are
never reused. An accepted decision is not rewritten: a new one supersedes it, and the old one says by which.

| # | Decision | Status |
| --- | --- | --- |
| [0001](0001-one-project-for-the-phone-and-the-panel.md) | The phone and the panel are one project | Accepted |
| [0002](0002-numbers-with-their-own-time.md) | Numbers with their own time go through the app, not images | Accepted |
| [0003](0003-features-are-modules-joined-by-one-line.md) | Features are modules joined by one line | Accepted |
| [0004](0004-the-session-owns-the-camera.md) | The session owns the camera, not the screen | Accepted |
| [0005](0005-mediapipe-for-the-face.md) | MediaPipe for the face, LiteRT for identity and age | Accepted |
| [0006](0006-the-image-leaves-only-by-cable.md) | The image is never kept and leaves only by cable | Accepted |
| [0007](0007-metro-joins-the-pieces.md) | Metro joins the pieces | Superseded by 0008 |
| [0008](0008-koin-joins-the-pieces.md) | Koin joins the pieces | Accepted |
| [0009](0009-the-lines-are-drawn-over-the-live-image.md) | The lines are drawn over the live image | Accepted |
| [0010](0010-a-detector-answers-image-by-image.md) | A detector answers image by image | Accepted |

## Template

```markdown
# NNNN. Title that states the decision

Date: YYYY-MM-DD · Status: accepted | superseded by NNNN

## Context
## Decision
## Discarded alternatives
## Consequences
```
