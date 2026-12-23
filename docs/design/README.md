# Sketches

How the screens look, approved by the owner before there was any code. The faces are drawn and the data is made up. They
move: in a clone of the repository, open each page in a browser and press its buttons. GitHub shows only their code.

## The live screen

Approved on 2026-12-19, for phase 2. [The page](live.html) has every color and size, one pixel for each dp, and takes
the letters from the Internet.

<img src="live-light.png" alt="In light: the camera with the lines over a drawn face and the answer below; the same with the list of data; the screen that asks for the permission; a wide window; and the icon" width="420"> <img src="live-dark.png" alt="The same in dark" width="420">

- **The colors** are the warm ones of the first sketches. The background is neutral, so that green, amber and red say
  something.
- **The letter** is Atkinson Hyperlegible, made to be read with poor sight. The numbers use its version of a fixed
  width, so they do not dance.
- **The icon** is an eye made of landmarks.
- **The contour and the arrow have a dark edge.** Without it, green does not stand out from the skin: 1.05 to 1 in the
  sketch. The arrow is white, because amber is for a microsleep.
- **The whole image of the camera is seen**, so whoever leaves it knows that they are not seen either.
- **The face** has the real size it has at 42 cm. [Its code](drawn-face.js) starts from the average face of MediaPipe,
  which [finds it](../research/live-checks.md#the-drawn-face), and is the model for the one of `core/testing`, which
  [draws the same](drawn-face.png).

## The first sketches

Approved on 2026-12-18. They settle what each place shows, and the panel of phase 3 starts from them.

| [The phone](phone.html) | [The panel](panel.html) |
| --- | --- |
| <img src="phone.png" alt="The camera with the lines over a drawn face, and below it: awake, it is you, around 34 years" width="240"> | <img src="panel.png" alt="The same camera, a large chart of the right eye with two events marked on it, and every measure by group" width="560"> |

What they settle:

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

What none of them settles:

- **The rest of the panel**: comparing measures, views, recordings and exporting. `docs/ROADMAP.md` lists it in phase 3.
- **The code.** Nothing here is copied to the app as it is.

They are not kept up to date. Once a screen exists, its previews say how it looks.
