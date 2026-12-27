# Workflow

How a change goes from an idea to `develop`, so that the last feature is as good as the first.

## Sessions

**One session per pull request, one for the spec of each feature, and a different one to review.** Every message sends
the whole conversation again: a long session spends more and answers worse.

| Situation | Do |
| --- | --- |
| Correcting the same pull request, context under 50% | Stay |
| Another pull request | New session |
| Two failed corrections of the same thing | New session, saying what was tried |
| The conversation was compacted | Finish the step, then a new session |

Anything a new session needs to know must be in the repository: if it is only in a conversation, it does not exist.

## Effort

Each piece of work says in the [roadmap](ROADMAP.md) the effort level it is done with. The session is set to it before
starting, every time.

| Level | For |
| --- | --- |
| medium | Copying, adapting and documenting with clear rules |
| high | Building from a closed spec: Gradle, screens, charts |
| extra | Logic with many cases, the camera, the connection, and ordinary reviews |
| max | What is expensive to undo: contracts of the core, critical specs, data about a face, the last review |

In configuration files, extra is written `xhigh`. Max lasts only for the session it is set in, and can overthink simple
work, so it is kept for what is critical. Opus for specs, the core and reviews; Sonnet is enough for a pull request with
a closed spec.

## The cycle of a feature

1. **Spec.** Claude asks, proposes the screens with a mockup and splits the work, following
   [the template](features/_TEMPLATE.md). It ends in a pull request with documents only. *Done when it has no open
   questions and the owner merges it.*
2. **Build.** One new session per pull request: a short plan, then the model with its tests, the data, and the screens
   with their previews. *Done when the "Done when" of its row is true.*
3. **Self-check.** Every check, the app used as a person would, and the whole diff read again against the spec. *Done
   when nothing is left to fix.*
4. **Open the pull request**, with the documents updated in it.
5. **Review** in another session, which reads but does not edit. *Done when every case of the spec and every rule has been
   looked at.*
6. **Correct** with new commits. **The owner approves and merges, always.**
7. **Close the feature.** The last pull request fills in "Learned" and writes down what is pending.

A fix or a tool change skips the spec: one session, one pull request, one test that fails without it.

A review looks, in this order, for: something the spec asks for and is missing; an image or data about a face that could
be stored or seen by who should not; a lost camera, face or connection that was not considered; a responsibility in the
wrong place; code that could be simpler. Each finding says its file, what would go wrong and whether it blocks.

## Checks

| Moment | What is checked |
| --- | --- |
| Claude runs a command | It does not skip the hooks, rewrite pushed history, push to the main branches, approve or merge |
| `git commit` | The message, and the style of the Kotlin code |
| `git push` | Tests, coverage, [faults put on purpose](#faults-put-on-purpose), detekt, lint, the architecture, the links and decisions of the documents, hidden debt, the two apps, and that the shared code compiles for iOS. If only documents change, just the rules of `quality/` |
| Pull request | All of it again, on a clean machine, and that the app shrunk with R8, as it is published, builds. It cannot be merged without it |

Once the core is closed, Claude cannot edit it outside a `core/*` branch. If a push takes more than 3 minutes, what is
slow moves to the pull request.

### Faults put on purpose

`./gradlew faults` changes the logic of each shared module, one fault at a time, and runs its tests with each one:
[PIT](https://pitest.org) turns a `+` into a `−`, a `<` into a `<=`, or takes a call out. It names the faults that no
test notices, with their file and their line, and fails when a module has less than 80% noticed. A module that did not
change is not tried again, and `./gradlew :core:vision:faults` tries only one. Read the list before the pull request, also
when it passes: with a limit of 80%, a hole is named but does not stop anybody.

A fault that is named is a hole in the tests until the opposite is shown. When nobody could notice it, a comment just
above its line says how many there are and why:

```kotlin
// 2 faults nobody could notice: whether a head at exactly 44° or 40° is still measured.
if (abs(head.turn) > MAX_TURN_DEGREES || abs(head.tilt) > MAX_TILT_DEGREES) return null
```

With any other number the check fails, so the comment cannot hide the fault of a test that becomes worse.

PIT looks at the compiled code, where Kotlin writes a lot by itself. These faults mean nothing and are not counted:

| Fault | In `core/vision` |
| --- | --- |
| In the getter of a property, which has no logic | `ImageFacts.light` giving 0 |
| In an inline function that nobody runs. Its copies are run, and count in the line that calls it | `placesOf`, copied twice into `clarityOf` |
| In the checks of null that Kotlin adds | The one of `numbers.copyOf()`, in `Gestures` |
| In the `Unit` that a lambda returns | None yet; it is in other modules |
| In what Kotlin writes to stop a coroutine and to go on with it: looking whether what it calls has stopped, returning that, and throwing its failure | None: it has no coroutines |

Composables are not counted either, because a screen has no figure to reach. Numbers are not changed: PIT can do it, but
most of those faults are in zeros that Kotlin writes. So a wrong constant still needs a test with its value by hand, and
the lists copied into `FaceLines` add nothing and take no time.

## Documents

| Document | When it changes |
| --- | --- |
| `CLAUDE.md` and `.claude/rules` | A rule was missing, or is not needed any more |
| `docs/VISION.md` | The owner changes what Argus is for |
| `docs/GLOSSARY.md` | A concept appears |
| `docs/ROADMAP.md` | In every pull request that finishes a piece of work, and when something is put off |
| `docs/WORKFLOW.md` | Something in the process failed |
| `docs/ARCHITECTURE.md` | In the pull request that changes the architecture |
| `docs/adr/` | With the decision. Never rewritten: superseded |
| `docs/features/<name>.md` | In every pull request of the feature |
| `docs/research/` | Never: it is what was measured or found out, with its date. A new trial is another report |
| `docs/design/` | Never: it is what was approved before building. Previews say how a screen looks |

`.claude/rules/general/` names nothing of this repository, so it can be copied to another. A new rule goes there only if
it would be true with another language and another product.
