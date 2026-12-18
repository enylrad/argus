# Sketches

How the live screen looks on the phone and on the panel. The owner approved both on 2026-12-18, before there was any
code. The face is drawn and the data is made up.

| [The phone](phone.html) | [The panel](panel.html) |
| --- | --- |
| <img src="phone.png" alt="The camera with the lines over a drawn face, and below it: awake, it is you, around 34 years" width="240"> | <img src="panel.png" alt="The same camera, a large chart of the right eye with two events marked on it, and every measure by group" width="560"> |

They move: in a clone of the repository, open each file in a browser and press its buttons. GitHub shows only their code.

## What they settle

- **The phone stays clean.** The camera above and the answers below. One button, not drawn here, opens the list of every
  measure, the same one the panel has.
- **The panel shows everything at once.** The same camera, a large chart of the measure that is chosen, with its minimum,
  mean and maximum, the events, and below them every measure by group.
- **The lines** follow the contour of the face, the eyebrows, the eyes, the irises, the nose and the lips. An arrow goes
  where the head points.
- **Their color means something**: green when awake, amber in a microsleep and red when asleep. There is always a text
  beside it that says the same.
- **What is drawn can be turned on and off**: the full mesh, only the contours, or the numbers. Each detector adds its
  own, such as how open each eye is, "it is you" or the age.

## What they do not settle

- **The exact colors, the type, the spacing and the icon.** They are chosen with the owner in phase 2, in light and dark,
  starting from here, and then live in `core/designsystem`.
- **The rest of the panel**: comparing measures, views, recordings and exporting. `docs/ROADMAP.md` lists it in phase 3.
- **The code.** Nothing here is copied to the app.

They are not kept up to date. Once a screen exists, its previews say how it looks.
