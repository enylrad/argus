# Glossary

One name per concept, in the code, the documents and the conversation. Add a term when it appears; change one only by
renaming it everywhere. "Not" lists the names that are not used for it. "In Spanish" is how the app says it.

## What is seen

| Term | Meaning | Not | In Spanish |
| --- | --- | --- | --- |
| Image | One image of the camera, with the time it was taken | Frame, picture, photo | Imagen |
| Live image | What the camera sees now, on the screen, with the lines over it | Preview | Imagen en vivo |
| Rhythm | How many images are analyzed: all of them, or 15 per second | Frame rate, FPS | Ritmo |
| Clarity | How clear an image is where the face is, from 0 to 1: its light and its sharpness | Quality | Claridad |
| Observation | What is measured in one image: how open the eyes and the mouth are, where the head points, the landmarks | Result, sample | Observación |
| Crop | The part of an image with the face, for what needs its pixels. It lives only in memory | Cutout, patch | Recorte |
| Landmark | One of the 478 points of a face | Keypoint | Punto |
| Contour | The lines of the oval of the face, the eyebrows, the eyes, the nose and the lips | Outline | Contorno |
| Mesh | The 1,322 lines that join each landmark to the ones around it | Grid, tessellation | Malla |
| Openness | How open an eye or the mouth is, from 0 (closed) to 1 | Ratio, score | Apertura |
| Gaze | Where the eyes look, from −1 to 1: aside, positive to the left of the person, and up. It is not an angle | Look | Mirada |
| Pose | How a head is in front of the lens: where it points and where it is. MediaPipe gives it as 16 numbers; that of the drawn face also says its eyes and its mouth | Matrix, transformation | Postura |
| Turn | The head to one side, positive to the left of the person | Yaw | Giro |
| Tilt | The head up or down, positive with the chin up | Pitch | Inclinación |
| Lean | The head towards a shoulder, positive to the left one | Roll | Ladeo |
| Closure | The eyes closed, from when they close until they open | | Cierre |
| Blink | A closure of less than half a second | Microsleep | Parpadeo |
| Gesture | One of the 51 movements of a face that MediaPipe measures, from 0 to 1: a smile, a raised eyebrow | Blendshape, expression | Gesto |
| Measure | One number worth watching, with its name, its unit and its range | Metric, stat, value | Dato |
| Unit | In what a measure is counted: its symbol, and how many decimals are worth reading | | Unidad |
| Group | The measures that are listed together under a title, such as Eyes or Head | Section, category | Grupo |
| Measurement | One number of a measure, with its own time | Sample, data point | Valor |
| Reading | What a detector concludes: awake, it is you, around 34 | Prediction, state | Lectura |
| Event | Something that happens at a moment: a microsleep, a yawn, a nod, looking away, leaving | Incident, notice | Suceso |
| Alert | The vibration and the sound when somebody falls asleep | Alarm, notification | Aviso |
| Overlay | What is drawn over the image; each one can be turned on and off | Mask, filter, layer | Capa |
| Card | What a feature shows of its reading below the live image | Chip, widget | Tarjeta |
| Microsleep | Eyes closed for a moment by somebody who is awake | Blink | Microsueño |
| Nod | The head falls and recovers | | Cabezada |
| Drawn face | The face made of lines that stands in for a real one in tests, previews and screenshots | Mock, dummy | Cara dibujada |

## Who is seen

| Term | Meaning | Not | In Spanish |
| --- | --- | --- | --- |
| Owner | The one person Argus learns to recognize | User, subject | Tú |
| Faceprint | The list of numbers kept of the owner's face, to recognize it | Embedding, template | Huella de la cara |
| Apparent age | The age a face appears to have | Age, real age | Edad aparente |

## How it is built

| Term | Meaning | Not |
| --- | --- | --- |
| Source | Where observations or measures come from: the camera, a drawn face, a recording, phone sensors | Input, provider |
| Sight | What a source says at a moment: an observation, or what blocks it | Signal, message |
| Blocker | Why a source sees nothing: it has no permission, there is no camera, another app has it, it is disabled or it is broken | Error, failure |
| Session | What turns the source on and off, measures it and hands out what is seen. There is only one | Pipeline, engine |
| Update | What the session says at a moment: the source is turning on, something blocks it, or what is seen and its conclusions | State, status |
| Detector | Turns observations over time into readings | Analyzer, classifier |
| Insight | What a feature follows in the face: its detector, its card, its overlays and its measures | Plugin, module |
| Conclusion | What an insight says of one image: a reading, that shows itself with the card, the overlays and the measures of its insight | Result |
| Output | Where results go besides the screen: the panel, a sound, a light | Sink, listener |
| Core | The modules every feature needs. It knows nothing of drowsiness, identity or age | Common, base |
| Feature | A module that adds one capability and can be removed | Plugin |
| Manifest | What a feature hands to the app: everything it brings, in one `Feature` | Registry, descriptor |
| Koin module | The class of a feature that lets the apps find its manifest, such as `SettingsModule`. A module, without more, is one of Gradle | Module |
| Screen | One place of the app, opened by its key | Page, route |
| Destinations | The screens of a feature, and the button that opens the first one | Navigation graph |
| Home | The screen the app opens with | Main, start |
| Way in | The button of the home that opens the first screen of another feature | Entry, shortcut |
| Contract | What a feature lets others use | API |
| Panel | The program for the computer | Dashboard, desktop app |
| View | The measures chosen to be seen together on the panel: Sleep, Face, Performance | Layout, tab |
| Recording | The observations and measures of a while, kept as numbers | Video, log, capture |
| Model | A trained network, in a file. The `model/` folder of a feature is something else: its logic | Weights |
| Processor | What runs a model: CPU, GPU or NPU | Accelerator, delegate |
| Test build | `debug` or `lab`. It can talk to the panel; `lab` is as fast as the published one | Internal, staging |
| Published build | The one anybody can install. It has no Internet permission | Production |
