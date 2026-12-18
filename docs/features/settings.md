# Settings

Status: done · Module: `feature/settings`

## Goal

Know which Argus is running and what it does with a face. It is also the first feature, and it proves that one is added
and taken out without touching the rest.

## Cases

1. From the home, "About" opens the screen. Its button, the system and the Escape key go back.
2. The version is the one of the app that is running, with its build: `0.1.0-dev`, `0.1.0-lab`, or `0.1.0`.
3. With large text or the phone turned, everything can be reached by scrolling.
4. The phone closes the app to free memory: it opens again on the same screen.

**Out of scope:** anything to adjust, which arrives with the alert, and the licenses, in phase 7.

## Data

None. **About the person:** nothing.

## Screens

**About**, the same on the phone and on the panel: the name, the version, what Argus is, and what happens to the images.

## Connections

- **Uses from other features:** nothing.
- **Offers to other features:** nothing.
- **Without this feature:** the home has one button less.

## Pull requests

| # | Delivers | Files | Level | Done when | State |
| --- | --- | --- | --- | --- | --- |
| 1 | About | `feature/settings` | high | Removing the feature is deleting its module and one line | [x] |

## Decisions

- **The version comes from each app**, through `AppVersion`. A module that both share cannot know which build it is in.

## Open questions

None.

## Learned

- The graph asks every app for its version, with or without this feature. If only this one used it, taking it out would
  leave a version nobody asks for, which Metro warns about, and warnings do not compile.
- The first real screen showed that one was seen through another during the back gesture. Now `shared` gives each its
  background, so no feature has to.
