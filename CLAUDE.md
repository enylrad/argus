# Argus

An app that watches a face with the phone's camera and says what it sees, live and on the device: drowsiness, whether it
is its owner, an apparent age. It is an experiment with hardware, so seeing the data matters as much as the answers.

This file is about Argus. The rules that hold in any repository of the owner (working together, code, tests, git) are in
`.claude/rules/general/`. Claude Code loads both; with another assistant, read them.

## Where things are

Read what the task needs, not everything.

| To | Read |
| --- | --- |
| Know what Argus is, and what it is not | [docs/VISION.md](docs/VISION.md) |
| Name anything | [docs/GLOSSARY.md](docs/GLOSSARY.md), always |
| Follow the process, or know what each level of effort is for | [docs/WORKFLOW.md](docs/WORKFLOW.md) |
| Work on a pull request, or put something off | Its entry in [docs/ROADMAP.md](docs/ROADMAP.md), or the accepted debt there |
| Know why something is the way it is | [docs/adr/](docs/adr/README.md) |
| Use a figure measured on the phone | [docs/research/](docs/research/live-checks.md), which corrects [the trial](docs/research/vision-trial.md) |
| Decide where code goes, or use the core | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| Write the spec of a feature | [docs/features/_TEMPLATE.md](docs/features/_TEMPLATE.md) |
| Build a screen | The approved sketches, in [docs/design/](docs/design/README.md) |

## The face is private

The repository is public and the app looks at a real person, so:

- No real face enters the repository: not in tests, previews, screenshots, recordings or issues. Use the drawn face.
- An image is never stored or logged. It leaves the phone only towards the owner's own panel, in the test builds.
- The published build has no Internet permission.

## What is particular here

- Branches start from `develop`: `feature/<name>`, `fix/<topic>`, `docs/<topic>`, `build/<topic>` or `core/<topic>`.
  `master` holds released versions only.
- Pull requests into `develop` are squashed; releases reach `master` with a merge commit.
- The product speaks English and Spanish.
- Only the emulator `Test_Phone` is used, and nothing is installed on a real phone without asking first.
