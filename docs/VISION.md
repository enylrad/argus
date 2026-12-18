# Vision

## What it is

Argus watches a face with the camera of a phone and says what it sees, live: whether the person is falling asleep,
whether it is its owner, and how old they look. It draws what it detects over the image of the camera and shows every
number behind each answer.

**It is an experiment with hardware.** It is not designed for one use, such as a car, a desk or a bed. What matters is
seeing the data, and adding pieces (another camera, a watch, a light) without redoing the ones that are there.

It is named after the giant with a hundred eyes, who never closed them all at once.

## Who it is for

One person: its owner, the only one it learns to recognize. The repository is public and its license is MIT, so anybody
can read the code, copy it and build their own.

## Where it is seen

| Place | What it shows |
| --- | --- |
| The phone | The camera with the lines over it and the answers below. Nothing else: the rest of the data is one button away |
| The panel, on a Windows computer | The same image and the same lines, large, with every measure, charts, events and recordings |

Android comes first. The shared code compiles for iOS from the first day, and its app comes later.

## What has to be true

1. **What it detects is seen while it happens**: lines that follow the face, without a delay that can be noticed.
2. **Everything that is measured can be seen, compared, recorded and exported**, not only the three answers.
3. **A new piece is added, not woven in.** Taking it away leaves the rest working.
4. **It works without a connection.** Everything is analyzed on the phone.
5. **A color never says something alone**: there is always a text beside it.
6. **A solid core first**, and then one thing at a time.

Every text is in English and Spanish, and every screen is in light and dark.

## What happens to a face

- It is analyzed on the phone and lives only in memory. No image is stored or written to a log.
- It leaves the phone only towards the owner's panel, through the cable and in the test builds. The published build has
  no Internet permission.
- A recording holds numbers, not video, and stays on the computer or the phone that made it.
- To recognize its owner, Argus keeps a list of numbers, encrypted and out of the backups, with a button to forget it.
- No real face enters the repository: tests, previews and screenshots use a drawn one.

## What it does not do

- **Keep anybody safe.** It is not for driving, and a photo of its owner could fool it.
- **Medicine.** The pulse through the camera, if it arrives, is a curiosity.
- **Say a real age.** It says the age a face appears to have.
- **Recognize several people.** It says "you", "somebody else" or "I don't know".
- **Watch in the background**, for now. The camera works while the app is on the screen. The design leaves room for it.
- **Be in an app store.** Each version is a signed APK in the releases of this repository.

## How wrong it can be

What the authors of each model or method publish. What Argus gets is measured and written in the spec of each feature.

| What | Error |
| --- | --- |
| Age, as one of nine ranges | The right one 61% of the times, and at most one away 97% ([tinylens](https://huggingface.co/tinylens/age-classifier-small)) |
| Age, in years | 7 years on average, and only from 18 to 75 ([Intel](https://github.com/openvinotoolkit/open_model_zoo/blob/master/models/intel/age-gender-recognition-retail-0013/README.md)) |
| Distance to the phone, from the size of the iris | 4.3% on average, 4.8% with glasses ([Google](https://research.google/blog/mediapipe-iris-real-time-iris-tracking-depth-estimation/)) |
| Pulse through the camera | About 4 beats per minute, and only 43% of the everyday videos gave one ([Google](https://arxiv.org/html/2503.03783v2)) |
